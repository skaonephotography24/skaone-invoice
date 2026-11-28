/* Endpoint login: /api/login */

const SESSION_MAX_AGE=60*60*24; // 24 jam
const COOKIE_NAME='skaone_session';

function hexToBytes(hex){
    const bytes=new Uint8Array(hex.length/2);
    for(let i=0;i<bytes.length;i++){
        bytes[i]=parseInt(hex.slice(i*2,i*2+2),16);
    }
    return bytes;
}

function bytesToHex(bytes){
    return Array.from(new Uint8Array(bytes))
        .map(byte=>byte.toString(16).padStart(2,'0'))
        .join('');
}

function base64UrlEncode(bytes){
    return btoa(String.fromCharCode(...new Uint8Array(bytes)))
        .replace(/\+/g,'-')
        .replace(/\//g,'_')
        .replace(/=+$/,'');
}

async function deriveHash(password, saltHex){
    const key=await crypto.subtle.importKey(
        'raw',
        new TextEncoder().encode(password),
        'PBKDF2',
        false,
        ['deriveBits']
    );

    const bits=await crypto.subtle.deriveBits(
        {
            name:'PBKDF2',
            hash:'SHA-256',
            salt:hexToBytes(saltHex),
            iterations:100000
        },
        key,
        256
    );

    return bytesToHex(bits);
}

async function verifyPassword(password, stored){
    if(!stored || !stored.includes(':')) return false;

    const [salt,expected]=stored.split(':');
    if(!salt || !/^[0-9a-f]+$/i.test(expected)) return false;

    let actual;
    try{
        actual=await deriveHash(password,salt);
    }catch(error){
        return false;
    }

    if(actual.length!==expected.length) return false;

    let difference=0;
    for(let i=0;i<actual.length;i++){
        difference|=actual.charCodeAt(i)^expected.charCodeAt(i);
    }
    return difference===0;
}

function json(data, status=200){
    return new Response(JSON.stringify(data),{
        status:status,
        headers:{'Content-Type':'application/json'}
    });
}

export async function onRequestPost({request,env}){
    let body;
    try{
        body=await request.json();
    }catch(error){
        return json({message:'Format tidak valid'},400);
    }

    const username=String(body.username || '').trim();
    const password=String(body.password || '');

    if(!username || !password){
        return json({message:'Username dan password wajib diisi'},400);
    }

    if(username!==env.ADMIN_USER || !(await verifyPassword(password,env.ADMIN_PASSWORD_HASH))){
        return json({message:'Username atau password salah'},401);
    }

    if(!env.SESSION_SECRET){
        return json({message:'Server belum dikonfigurasi'},500);
    }

    const payload=base64UrlEncode(new TextEncoder().encode(JSON.stringify({
        u:username,
        exp:Date.now()+SESSION_MAX_AGE*1000
    })));

    const key=await crypto.subtle.importKey(
        'raw',
        new TextEncoder().encode(env.SESSION_SECRET),
        {name:'HMAC',hash:'SHA-256'},
        false,
        ['sign']
    );

    const signature=base64UrlEncode(
        await crypto.subtle.sign('HMAC',key,new TextEncoder().encode(payload))
    );

    const token=payload+'.'+signature;

    /* token juga dikirim di body untuk aplikasi native; cookie tetap untuk web */
    return new Response(JSON.stringify({ok:true, token:token}),{
        status:200,
        headers:{
            'Content-Type':'application/json',
            'Set-Cookie':
                COOKIE_NAME+'='+encodeURIComponent(token)+
                '; Path=/'+
                '; Max-Age='+SESSION_MAX_AGE+
                '; HttpOnly'+
                (request.url.startsWith('https://') ? '; Secure' : '')+
                '; SameSite=Lax'
        }
    });
}

export async function onRequest(){
    return new Response('Method Not Allowed',{status:405});
}
