import { defaultGlass, normalizeGlass, glassVertexShader, glassFragmentShader } from './lunaxy-glass-material.mjs';

export function createLunaxyGlassPass(THREE, renderer) {
  const uniforms = {
    backdrop: { value: null },
    size: { value: new THREE.Vector2() },
    ...Object.fromEntries(Object.entries(defaultGlass).map(([key, value]) => [key, { value }])),
  };
  const material = new THREE.ShaderMaterial({
    uniforms, vertexShader: glassVertexShader, fragmentShader: glassFragmentShader,
    depthTest: false, depthWrite: false, toneMapped: false,
  });
  const scene = new THREE.Scene();
  const camera = new THREE.Camera();
  const geometry = new THREE.PlaneGeometry(2, 2);
  const mesh = new THREE.Mesh(geometry, material);
  mesh.frustumCulled = false;
  scene.add(mesh);

  const origin = new THREE.Vector2();
  const buffer = new THREE.Vector2();
  const previousViewport = new THREE.Vector4();
  let disposed = false;

  return {
    setParameters(input) {
      for (const [name, value] of Object.entries(normalizeGlass(input))) uniforms[name].value = value;
    },
    draw(rect) {
      if (disposed || renderer.getContext().isContextLost()) return false;
      const canvas = renderer.domElement.getBoundingClientRect();
      if (!canvas.width || !canvas.height || rect.width <= 0 || rect.height <= 0) return false;
      renderer.getDrawingBufferSize(buffer);
      const sx = buffer.x / canvas.width;
      const sy = buffer.y / canvas.height;
      const x = Math.round((rect.left - canvas.left) * sx);
      const y = Math.round((canvas.bottom - rect.bottom) * sy);
      const width = Math.round((rect.right - canvas.left) * sx) - x;
      const height = Math.round((canvas.bottom - rect.top) * sy) - y;
      if (width < 1 || height < 1 || x < 0 || y < 0 || x + width > buffer.x || y + height > buffer.y) return false;

      const texture = uniforms.backdrop.value;
      if (!texture || texture.image.width !== width || texture.image.height !== height) {
        texture?.dispose();
        const backdrop = new THREE.FramebufferTexture(width, height);
        backdrop.minFilter = backdrop.magFilter = THREE.LinearFilter;
        uniforms.backdrop.value = backdrop;
      }
      uniforms.size.value.set(rect.width, rect.height);
      const dpr = renderer.getPixelRatio();
      const clear = renderer.autoClear;
      renderer.getViewport(previousViewport);
      try {
        renderer.copyFramebufferToTexture(origin.set(x, y), uniforms.backdrop.value);
        renderer.autoClear = false;
        renderer.setViewport((x + .01) / dpr, (y + .01) / dpr, (width + .01) / dpr, (height + .01) / dpr);
        renderer.render(scene, camera);
        return true;
      } finally {
        renderer.autoClear = clear;
        renderer.setViewport(previousViewport);
      }
    },
    dispose() {
      if (disposed) return;
      disposed = true;
      uniforms.backdrop.value?.dispose();
      geometry.dispose();
      material.dispose();
    },
  };
}
