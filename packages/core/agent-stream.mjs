// Extracted safe SSE decode/reply preview from Nexa Stable 1.0.72. Supply host transport and timeouts.
export function replyPrefix(raw){
 let s=String(raw).trimStart();const fence=String.fromCharCode(96).repeat(3);if(s.startsWith(fence))s=s.slice(3).replace(/^json\s*/i,'').trimStart();
 const match=s.match(/^\{\s*"reply"\s*:\s*"/);if(!match)return '';
 let encoded='',i=match[0].length;
 for(;i<s.length;i++){const ch=s[i];if(ch==='"')break;if(ch==='\\'){if(i+1>=s.length)break;const e=s[i+1];if(e==='u'){if(i+5>=s.length||!/^[0-9a-f]{4}$/i.test(s.slice(i+2,i+6)))break;encoded+=s.slice(i,i+6);i+=5;}else{if(!'"/\\bfnrt'.includes(e))break;encoded+=ch+e;i++;}}else{if(ch.charCodeAt(0)<32)break;encoded+=ch;}}
 try{let value=JSON.parse('"'+encoded+'"');if(/[\uD800-\uDBFF]$/.test(value))value=value.slice(0,-1);return value;}catch(_){return '';}
}
export async function decodeStream(response,options={},arm=()=>{}){
 if(!response.body?.getReader)throw Error('当前 WebView 不支持流式读取');
 const reader=response.body.getReader(),decoder=new TextDecoder('utf-8');let buffer='',event=[],text='',done=false;
 function dispatch(){if(!event.length)return;const data=event.join('\n');event=[];if(data==='[DONE]'){done=true;return;}
  let packet;try{packet=JSON.parse(data);}catch(_){throw Error('流式响应事件格式无效');}
  if(packet.error)throw Error('服务商流式响应错误');
  const choice=packet.choices?.[0],delta=choice?.delta?.content;
  if(typeof delta==='string'&&delta){text+=delta;if(text.length>30000)throw Error('模型回复超过长度限制');options.onDelta?.(text);}
  else if(typeof choice?.delta?.reasoning_content==='string')options.onPhase?.('reasoning');
 }
 function line(s){s=s.replace(/\r$/,'');if(!s){dispatch();return;}if(s.startsWith('data:'))event.push(s.slice(5).replace(/^ /,''));}
 try{while(!done){if(options.signal?.aborted)throw Error('请求已取消');const part=await reader.read();arm(options.idle||45000);buffer+=decoder.decode(part.value||new Uint8Array(),{stream:!part.done});if(buffer.length>100000)throw Error('流式事件过大');
  let n;while((n=buffer.indexOf('\n'))>=0){line(buffer.slice(0,n));buffer=buffer.slice(n+1);}if(part.done){if(buffer)line(buffer);dispatch();break;}
 }}finally{try{await reader.cancel();}catch(_){}}
 return text;
}

