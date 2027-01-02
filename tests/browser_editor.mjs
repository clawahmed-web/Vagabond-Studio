import { chromium } from "playwright";

const browser = await chromium.launch({ headless: true });
const page = await browser.newPage({ viewport: { width: 1440, height: 900 } });
try {
  await page.goto("http://127.0.0.1:8765/editor/", { waitUntil: "networkidle" });

  await page.getByRole("button", { name: /rectangle/i }).click();
  const shape = page.locator("#canvas rect[data-id]");
  await shape.waitFor({ state: "visible" });

  const width = page.locator("#width");
  await width.fill("220");
  await width.dispatchEvent("change");
  if (await shape.getAttribute("width") !== "220") {
    throw new Error("Inspector width edit did not update the selected SVG object.");
  }

  await page.locator("#timelineProperty").selectOption("x");
  await page.locator("#timelineFrame").evaluate(el => {
    el.value = "0";
    el.dispatchEvent(new Event("input", { bubbles: true }));
  });
  await page.locator("#addKeyframe").click();
  const keyframes = page.locator("#keyframeList");
  if (!(await keyframes.innerText()).includes("shape-1 · x · 0:100")) {
    throw new Error("Timeline did not expose the inserted X keyframe.");
  }

  await page.locator("#timelineFrame").evaluate(el => {
    el.value = "30";
    el.dispatchEvent(new Event("input", { bubbles: true }));
  });
  await page.locator("#playTimeline").click();
  await page.locator("#pauseTimeline").click();
  if (!(await page.locator("#status").innerText()).includes("Playback paused")) {
    throw new Error("Timeline playback did not enter the paused state.");
  }

  await page.locator("#stopTimeline").click();
  if (await page.locator("#timelineFrame").inputValue() !== "0") {
    throw new Error("Timeline stop did not return the playhead to frame zero.");
  }
  if (!(await page.locator("#status").innerText()).includes("Playback stopped at frame 0")) {
    throw new Error("Timeline stop did not expose its stopped state.");
  }

  console.log("Browser editor smoke passed: add shape, edit property, add keyframe, scrub, pause and stop.");
} finally {
  await browser.close();
}
