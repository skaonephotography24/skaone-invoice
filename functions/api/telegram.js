/* Endpoint pengirim invoice PDF ke Telegram: /api/telegram
 * Menerima cookie (web) maupun bearer token (aplikasi native).
 * Token bot tidak pernah dikirim ke client. */

import { getToken, verifyToken, json, buildCaption } from '../_lib/auth.js';

const MAX_PDF_BYTES = 10 * 1024 * 1024; // 10 MB

function safeFileName(name) {
    return String(name || 'invoice.pdf').replace(/[^a-zA-Z0-9._-]/g, '_');
}

function field(form, key) {
    const value = form.get(key);
    return typeof value === 'string' ? value : '';
}

export async function onRequestPost({ request, env }) {
    if (!env.TELEGRAM_BOT_TOKEN || !env.TELEGRAM_CHAT_ID) {
        return json({ message: 'Telegram belum dikonfigurasi pada server' }, 503);
    }

    if (!(await verifyToken(getToken(request), env.SESSION_SECRET))) {
        return json({ message: 'Sesi tidak valid. Silakan login kembali' }, 401);
    }

    let form;
    try {
        form = await request.formData();
    } catch (error) {
        return json({ message: 'Format pengiriman tidak valid' }, 400);
    }

    const pdf = form.get('pdf');
    if (!pdf || typeof pdf === 'string' || typeof pdf.arrayBuffer !== 'function') {
        return json({ message: 'File PDF wajib diunggah' }, 400);
    }

    let bytes;
    try {
        bytes = new Uint8Array(await pdf.arrayBuffer());
    } catch (error) {
        return json({ message: 'Gagal membaca file PDF' }, 400);
    }

    if (!bytes.length) {
        return json({ message: 'File PDF kosong' }, 400);
    }

    if (bytes.length > MAX_PDF_BYTES) {
        return json({ message: 'PDF terlalu besar (maksimal 10 MB)' }, 413);
    }

    const caption = buildCaption({
        invoiceNumber: field(form, 'invoiceNumber'),
        nama: field(form, 'nama'),
        alamat: field(form, 'alamat'),
        tanggal: field(form, 'tanggal'),
        jatuhTempo: field(form, 'jatuhTempo'),
        subtotal: field(form, 'subtotal'),
        dp: field(form, 'dp'),
        sisa: field(form, 'sisa'),
        status: field(form, 'status')
    });

    const outgoing = new FormData();
    outgoing.append('chat_id', env.TELEGRAM_CHAT_ID);
    outgoing.append('document', new Blob([bytes], { type: 'application/pdf' }), safeFileName(pdf.name));
    outgoing.append('caption', caption);
    if (env.TELEGRAM_TOPIC_ID) {
        outgoing.append('message_thread_id', env.TELEGRAM_TOPIC_ID);
    }

    let response;
    try {
        response = await fetch(
            'https://api.telegram.org/bot' + env.TELEGRAM_BOT_TOKEN + '/sendDocument',
            { method: 'POST', body: outgoing }
        );
    } catch (error) {
        return json({ message: 'Tidak dapat terhubung ke Telegram' }, 502);
    }

    let data = {};
    try {
        data = await response.json();
    } catch (error) {
        data = {};
    }

    if (!response.ok || !data.ok) {
        return json({
            message: data.description || 'Telegram menolak pengiriman (' + response.status + ')'
        }, 502);
    }

    return json({ ok: true, message_id: data.result && data.result.message_id });
}

export async function onRequest() {
    return new Response('Method Not Allowed', { status: 405 });
}
