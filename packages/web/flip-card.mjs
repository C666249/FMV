/** Web dual-face card. Both faces remain mounted; DOM order/scroll position are preserved. */
export function createFlipCard(element,{front,back,duration=420}={}){
  if(!element||!front||!back)throw new Error('Card, front and back are required');
  if(!element.contains(front)||!element.contains(back))throw new Error('Both face elements must be mounted inside the card');
  const inner=element.querySelector('.fmv-flip-inner');
  if(!inner)throw new Error('The card must contain .fmv-flip-inner');
  let revealed=false;
  const reduce=()=>window.matchMedia?.('(prefers-reduced-motion: reduce)').matches;
  function updateFocus(){
    front.inert=revealed; back.inert=!revealed;
    front.setAttribute('aria-hidden',String(revealed));
    back.setAttribute('aria-hidden',String(!revealed));
  }
  function setBack(value){
    revealed=!!value;
    inner.style.transitionDuration=`${reduce()?100:duration}ms`;
    inner.style.transform=`rotateY(${revealed?180:0}deg)`;
    element.dataset.back=String(revealed);
    updateFocus();
  }
  updateFocus();setBack(false);
  return {setBack,flip:()=>setBack(!revealed),get isBack(){return revealed;}};
}
