/* Endpoint cek status login: /api/session */

const COOKIE_NAME='skaone_session';

function base64UrlToBytes(value){
    let str=value.replace(/-/g,'+').replace(/_/g,'/');
    while(str.length%4) str+='=';
    const binary=atob(str);
    return Uint8Array.from(binary,char=>char.charCodeAt(0));
}

async function verifyToken(token, secret){
    if(!token || !secret) return false;

    const parts=token.split('.');
    if(parts.length!==2) return false;

    const [payload,signature]=parts;

    let key;
    try{
        key=await crypto.subtle.importKey(
            'raw',
            new TextEncoder().encode(secret),
            {name:'HMAC',hash:'SHA-256'},
            false,
            ['verify']
        );
    }catch(error){
        return false;
    }

    let valid=false;
    try{
        valid=await crypto.subtle.verify(
            'HMAC',
            key,
            base64UrlToBytes(signature),
            new TextEncoder().encode(payload)
        );
    }catch(error){
        return false;
    }

    if(!valid) return false;

    try{
        const data=JSON.parse(new TextDecoder().decode(base64UrlToBytes(payload)));
        return !!(data.exp && Date.now()<data.exp);
    }catch(error){
        return false;
    }
}

export async function onRequestGet({request,env}){
    const cookie=request.headers.get('Cookie') || '';
    const match=cookie.match(new RegExp('(?:^|;\\s*)'+COOKIE_NAME+'=([^;]+)'));
    const cookieToken=match ? decodeURIComponent(match[1]) : '';

    /* Bearer token dipakai aplikasi native. Cookie masih jalur utama untuk web. */
    const auth=request.headers.get('Authorization') || '';
    const bearer=auth.match(/^Bearer\s+(.+)$/i);
    const token=bearer ? bearer[1].trim() : cookieToken;

    const authenticated=await verifyToken(token,env.SESSION_SECRET);

    return new Response(JSON.stringify({authenticated:authenticated}),{
        status:authenticated ? 200 : 401,
        headers:{'Content-Type':'application/json'}
    });
}
