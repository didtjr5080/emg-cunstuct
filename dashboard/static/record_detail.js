const emgCanvas = document.getElementById("emgChart");
const handCanvas = document.getElementById("handPath");

function drawEmg() {
  const samples = window.EMG_SAMPLES || [];
  const ctx = emgCanvas.getContext("2d");
  ctx.clearRect(0, 0, emgCanvas.width, emgCanvas.height);
  ctx.strokeStyle = "#0f766e";
  ctx.lineWidth = 2;
  ctx.beginPath();
  samples.forEach((sample, index) => {
    const x = (index / Math.max(samples.length - 1, 1)) * emgCanvas.width;
    const rawValue = sample.normalized_value ?? sample.value;
    const value = Math.max(0, Math.min(1, Number(rawValue)));
    const y = emgCanvas.height - value * emgCanvas.height;
    if (index === 0) ctx.moveTo(x, y);
    else ctx.lineTo(x, y);
  });
  ctx.stroke();
}

function drawHandPath() {
  const samples = window.HAND_SAMPLES || [];
  const ctx = handCanvas.getContext("2d");
  ctx.clearRect(0, 0, handCanvas.width, handCanvas.height);
  ctx.strokeStyle = "#dfe4ea";
  ctx.lineWidth = 1;
  for (let i = 1; i < 5; i += 1) {
    const pos = (i / 5) * handCanvas.width;
    ctx.beginPath();
    ctx.moveTo(pos, 0);
    ctx.lineTo(pos, handCanvas.height);
    ctx.moveTo(0, pos);
    ctx.lineTo(handCanvas.width, pos);
    ctx.stroke();
  }

  ctx.strokeStyle = "#0f766e";
  ctx.lineWidth = 2;
  ctx.beginPath();
  samples.forEach((sample, index) => {
    const x = Math.max(0, Math.min(1, Number(sample.x))) * handCanvas.width;
    const y = Math.max(0, Math.min(1, Number(sample.y))) * handCanvas.height;
    if (index === 0) ctx.moveTo(x, y);
    else ctx.lineTo(x, y);
  });
  ctx.stroke();

  if (samples.length > 0) {
    const last = samples[samples.length - 1];
    ctx.fillStyle = "#b42318";
    ctx.beginPath();
    ctx.arc(Number(last.x) * handCanvas.width, Number(last.y) * handCanvas.height, 6, 0, Math.PI * 2);
    ctx.fill();
  }
}

drawEmg();
drawHandPath();
