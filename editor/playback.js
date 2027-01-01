"use strict";
(() => {
  const frame = document.getElementById("timelineFrame");
  const readout = document.getElementById("frameValue");
  const panel = document.querySelector(".timeline-panel");
  const status = document.getElementById("status");
  if (!frame || !readout || !panel || !status) return;

  const controls = document.createElement("div");
  controls.className = "tools";
  controls.setAttribute("aria-label", "Timeline playback controls");
  const play = document.createElement("button");
  play.type = "button";
  play.id = "playTimeline";
  play.textContent = "Play";
  const pause = document.createElement("button");
  pause.type = "button";
  pause.id = "pauseTimeline";
  pause.textContent = "Pause";
  const stop = document.createElement("button");
  stop.type = "button";
  stop.id = "stopTimeline";
  stop.textContent = "Stop";
  controls.append(play, pause, stop);
  panel.insertBefore(controls, document.getElementById("keyframeList"));

  let running = false;
  let request = 0;
  let lastTime = 0;
  let elapsed = 0;
  const fps = 30;
  const frameDuration = 1000 / fps;

  function setFrame(value) {
    const maximum = Number(frame.max);
    const next = Math.max(0, Math.min(maximum, Math.floor(value)));
    frame.value = String(next);
    frame.dispatchEvent(new Event("input", { bubbles: true }));
  }
  function halt() {
    running = false;
    if (request) cancelAnimationFrame(request);
    request = 0;
    lastTime = 0;
    elapsed = 0;
  }
  function tick(now) {
    if (!running) return;
    if (!lastTime) lastTime = now;
    elapsed += Math.min(250, now - lastTime);
    lastTime = now;
    const steps = Math.floor(elapsed / frameDuration);
    if (steps > 0) {
      elapsed -= steps * frameDuration;
      const next = Number(frame.value) + steps;
      if (next >= Number(frame.max)) {
        setFrame(Number(frame.max));
        halt();
        status.textContent = "Playback complete. Browser preview only; Python bridge is not connected.";
        return;
      }
      setFrame(next);
    }
    request = requestAnimationFrame(tick);
  }
  play.addEventListener("click", () => {
    if (running) return;
    if (Number(frame.value) >= Number(frame.max)) setFrame(0);
    running = true;
    lastTime = 0;
    request = requestAnimationFrame(tick);
    status.textContent = "Playing timeline preview at 30 FPS. Browser interpolation; Python bridge not connected.";
  });
  pause.addEventListener("click", () => {
    if (!running) return;
    halt();
    status.textContent = "Playback paused at frame " + frame.value + ".";
  });
  stop.addEventListener("click", () => {
    halt();
    setFrame(0);
    status.textContent = "Playback stopped at frame 0.";
  });
  document.addEventListener("visibilitychange", () => {
    if (document.hidden && running) {
      halt();
      status.textContent = "Playback paused because the editor tab is hidden.";
    }
  });
})();