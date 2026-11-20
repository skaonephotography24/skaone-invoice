/* Melindungi halaman kasir. File yang diawali "_" bukan merupakan route. */

const COOKIE_NAME = 'skaone_session';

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

function getToken(request){
    const cookie=request.headers.get('Cookie') || '';
    const match=cookie.match(new RegExp('(?:^|;\\s*)'+COOKIE_NAME+'=([^;]+)'));
    return match ? decodeURIComponent(match[1]) : '';
}

export async function onRequest({request,env,next}){
    const path=new URL(request.url).pathname;

    if(path!=='/' && path!=='/index.html'){
        return next();
    }

    if(await verifyToken(getToken(request), env.SESSION_SECRET)){
        return next();
    }

    return Response.redirect(new URL('/login.html',request.url).toString(),302);
}
