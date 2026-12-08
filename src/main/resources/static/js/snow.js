(() => {
  const canvas = document.getElementById('snow');
  if (!canvas) return;
  const ctx = canvas.getContext('2d');
  let w, h;

  const resize = () => {
    w = canvas.width = window.innerWidth;
    h = canvas.height = window.innerHeight;
  };
  resize();
  window.addEventListener('resize', resize);

  const makeFlake = (randomY = false) => ({
    x: Math.random() * w,
    y: randomY ? Math.random() * h : -10,
    r: Math.random() * 3 + 1,
    speed: Math.random() + 0.5,
    drift: Math.random() * Math.PI * 2,
    opacity: Math.random() * 0.5 + 0.4,
  });
  const flakes = Array.from({ length: 150 }, () => makeFlake(true));

  const draw = () => {
    ctx.clearRect(0, 0, w, h);
    for (const f of flakes) {
      f.y += f.speed;
      f.drift += 0.01;
      f.x += Math.sin(f.drift) * 0.5;
      if (f.y > h + 10) Object.assign(f, makeFlake());
      ctx.beginPath();
      ctx.arc(f.x, f.y, f.r, 0, Math.PI * 2);
      ctx.fillStyle = `rgba(255,255,255,${f.opacity})`;
      ctx.fill();
    }
    requestAnimationFrame(draw);
  };
  draw();
})();