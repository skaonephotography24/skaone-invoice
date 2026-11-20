/* Endpoint logout: /api/logout */

export async function onRequestPost({request}){
    const secure=(request && request.url.startsWith('https://')) ? '; Secure' : '';

    return new Response(JSON.stringify({ok:true}),{
        status:200,
        headers:{
            'Content-Type':'application/json',
            'Set-Cookie':
                'skaone_session=; Path=/; Max-Age=0; HttpOnly'+secure+'; SameSite=Lax'
        }
    });
}

export async function onRequest(){
    return new Response('Method Not Allowed',{status:405});
}
