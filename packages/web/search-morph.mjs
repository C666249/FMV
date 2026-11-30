const clamp01=x=>Math.max(0,Math.min(1,x));
function springProgress(t,omega=7.2,zeta=.94){
 t=clamp01(t);if(t===0||t===1)return t;
 const d=Math.sqrt(1-zeta*zeta),wd=omega*d;
 const response=x=>1-Math.exp(-zeta*omega*x)*(Math.cos(wd*x)+zeta/d*Math.sin(wd*x));
 return clamp01(response(t)/response(1));
}

const defaults=Object.freeze({sink:300,hold:30,grow:350,close:1080});
function geometry(p,width,timing=defaults){
 const sinkMs=Math.max(1,Number(timing.sink)||1),holdMs=Math.max(0,Number(timing.hold)||0),growMs=Math.max(1,Number(timing.grow)||1),total=sinkMs+holdMs+growMs;
 const sink=springProgress(clamp01(p)*total/sinkMs,6.8),grow=springProgress((clamp01(p)*total-sinkMs-holdMs)/growMs,7.0);
 const field=Math.min(width,42+(width-42)*grow),input=springProgress((grow-.28)/.64,5.5),close=springProgress((grow-.57)/.43,5.5);
 return {height:54*sink,width:field,x:Math.max(0,width-field),y:42*sink+grow,fieldOpacity:springProgress((grow-.015)/.68,5.8),input,close,inputOffset:9*(1-input),closeOffset:7*(1-close)};
}
function mountSearchMorph(root,{timing=()=>defaults,focus=false}={}){
 let p=0,goal=0,raf=0,seq=0;const icon=root.querySelector(".sm-icon"),input=root.querySelector("input"),close=root.querySelector(".sm-close");
 const width=()=>root.querySelector(".sm-head").clientWidth;
 const paint=()=>{const g=geometry(p,width(),timing());for(const [k,v] of Object.entries({h:g.height+"px",w:g.width+"px",x:g.x+"px",y:g.y+"px",o:g.fieldOpacity,i:g.input,c:g.close,ix:g.inputOffset+"px",cx:g.closeOffset+"px"}))root.style.setProperty("--sm-"+k,v)};
 const set=target=>{target=target?1:0;goal=target;cancelAnimationFrame(raf);const ticket=++seq,from=p,t=timing(),ms=(target?Number(t.sink)+Number(t.hold)+Number(t.grow):Number(t.close))*Math.abs(target-from);
 if(target)root.classList.add("sm-engaged");root.classList.remove("sm-ready");input.tabIndex=-1;close.tabIndex=-1;icon.setAttribute("aria-expanded",String(!!target));if(!target)input.blur();
 const finish=()=>{p=target;paint();if(target){root.classList.add("sm-ready");input.tabIndex=0;close.tabIndex=0;if(focus)input.focus({preventScroll:true})}else root.classList.remove("sm-engaged")};
 if(ms<1||matchMedia("(prefers-reduced-motion: reduce)").matches){finish();return}
 let start=null;function frame(now){if(ticket!==seq||!root.isConnected)return;if(start===null)start=now;const k=clamp01((now-start)/ms);p=from+(target-from)*k;paint();if(k<1)raf=requestAnimationFrame(frame);else finish()}raf=requestAnimationFrame(frame)};
 const toggle=()=>set(!goal);icon.addEventListener("click",toggle);close.addEventListener("click",()=>set(0));input.addEventListener("keydown",e=>{if(e.key==="Enter"||e.key==="Escape"){e.preventDefault();set(0)}});const obs=typeof ResizeObserver!=="undefined"?new ResizeObserver(paint):null;obs?.observe(root);paint();return {set,toggle,paint,destroy(){++seq;cancelAnimationFrame(raf);obs?.disconnect();icon.removeEventListener("click",toggle)}}
}
export { defaults, springProgress, geometry, mountSearchMorph };
