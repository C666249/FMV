export function positionTabUnderline(track, line, tab, { animate = false } = {}) {
  const left = tab.offsetLeft;
  const right = left + tab.offsetWidth;
  if (animate) {
    const currentCenter = line.offsetLeft + line.offsetWidth / 2;
    line.dataset.slide = (left + right) / 2 > currentCenter ? 'right' : 'left';
  } else {
    delete line.dataset.slide;
  }
  line.style.left = `${left}px`;
  line.style.right = `${track.clientWidth - right}px`;
}
