/* Helper autentikasi bersama. Folder diawali "_" sehingga bukan merupakan route. */

const COOKIE_NAME = 'skaone_session';

function base64UrlToBytes(value) {
    let str = value.replace(/-/g, '+').replace(/_/g, '/');
    while (str.length % 4) str += '=';
    const binary = atob(str);
    return Uint8Array.from(binary, char => char.charCodeAt(0));
}

export async function verifyToken(token, secret) {
    if (!token || !secret) return false;

    const parts = token.split('.');
    if (parts.length !== 2) return false;

    const [payload, signature] = parts;

    let key;
    try {
        key = await crypto.subtle.importKey(
            'raw',
            new TextEncoder().encode(secret),
            { name: 'HMAC', hash: 'SHA-256' },
            false,
            ['verify']
        );
    } catch (error) {
        return false;
    }

    let valid = false;
    try {
        valid = await crypto.subtle.verify(
            'HMAC',
            key,
            base64UrlToBytes(signature),
            new TextEncoder().encode(payload)
        );
    } catch (error) {
        return false;
    }

    if (!valid) return false;

    try {
        const data = JSON.parse(new TextDecoder().decode(base64UrlToBytes(payload)));
        return !!(data.exp && Date.now() < data.exp);
    } catch (error) {
        return false;
    }
}

export function getCookieToken(request) {
    const cookie = request.headers.get('Cookie') || '';
    const match = cookie.match(new RegExp('(?:^|;\\s*)' + COOKIE_NAME + '=([^;]+)'));
    return match ? decodeURIComponent(match[1]) : '';
}

/* Bearer token dipakai aplikasi native; cookie tetap jalur utama untuk web. */
export function getBearerToken(request) {
    const header = request.headers.get('Authorization') || '';
    const match = header.match(/^Bearer\s+(.+)$/i);
    return match ? match[1].trim() : '';
}

export function getToken(request) {
    return getBearerToken(request) || getCookieToken(request);
}

export function json(data, status = 200) {
    return new Response(JSON.stringify(data), {
        status: status,
        headers: { 'Content-Type': 'application/json' }
    });
}

/* Caption dirakit di server supaya format web dan aplikasi identik. */

const MONTHS = ['Jan', 'Feb', 'Mar', 'Apr', 'Mei', 'Jun', 'Jul', 'Agu', 'Sep', 'Okt', 'Nov', 'Des'];

function cleanValue(value) {
    return String(value == null || value === '' ? '-' : value)
        .replace(/[\r\n]+/g, ' ')
        .slice(0, 140);
}

function formatDate(value) {
    const text = cleanValue(value);
    const match = text.match(/^(\d{4})-(\d{2})-(\d{2})$/);
    if (!match) return text;
    const month = MONTHS[parseInt(match[2], 10) - 1];
    return month ? match[3] + ' ' + month + ' ' + match[1] : text;
}

function formatStatus(value) {
    const text = cleanValue(value);
    if (text === 'Lunas') return '🟢 ' + text;
    if (text === 'Belum Lunas (DP)') return '🟠 ' + text;
    return '⚪ ' + text;
}

export function buildCaption(meta = {}) {
    const lines = [
        '🧾 INVOICE SKAONE',
        '• No. Invoice: ' + cleanValue(meta.invoiceNumber),
        '• Tanggal: ' + formatDate(meta.tanggal),
        '• Jatuh Tempo: ' + formatDate(meta.jatuhTempo),
        '• Status: ' + formatStatus(meta.status),
        '',
        '👤 Pemesan',
        '• Nama: ' + cleanValue(meta.nama),
        '• Alamat: ' + cleanValue(meta.alamat),
        '',
        '💰 Pembayaran',
        '• Subtotal: ' + cleanValue(meta.subtotal),
        '• Uang Muka: ' + cleanValue(meta.dp),
        '• Sisa Tagihan: ' + cleanValue(meta.sisa),
        '',
        'Terima kasih telah menggunakan jasa SkaOne Photography.'
    ];

    return lines.join('\n').slice(0, 1000);
}
