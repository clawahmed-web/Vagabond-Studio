import { chromium } from "playwright";
import { mkdtemp, readFile, writeFile } from "node:fs/promises";
import os from "node:os";
import path from "node:path";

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

  const tempDir = await mkdtemp(path.join(os.tmpdir(), "vagabond-project-smoke-"));
  const projectPath = path.join(tempDir, "roundtrip.json");
  const downloadPromise = page.waitForEvent("download");
  await page.locator("#save").click();
  const projectDownload = await downloadPromise;
  await projectDownload.saveAs(projectPath);
  const exported = JSON.parse(await readFile(projectPath, "utf8"));
  if (exported.format !== "vagabond-project" ||
      exported.scene.objects[0]?.width !== 220 ||
      exported.timeline.tracks[0]?.keys[0]?.frame !== 0) {
    throw new Error("Project export did not preserve scene and timeline data.");
  }

  page.once("dialog", dialog => dialog.accept());
  await page.locator("#new").click();
  await page.locator("#open").setInputFiles(projectPath);
  await page.getByText(/Project opened\./).waitFor();
  if (await page.locator("#canvas rect[data-id]").getAttribute("width") !== "220" ||
      !(await page.locator("#keyframeList").innerText()).includes("shape-1 · x · 0:100")) {
    throw new Error("Project round-trip did not restore the edited shape and keyframe.");
  }

  const malformedPath = path.join(tempDir, "malformed.json");
  await writeFile(malformedPath, JSON.stringify({
    format: "vagabond-project",
    version: 1,
    scene: { version: 1, objects: [{ id: "bad", type: "rect", x: 0, y: 0, width: -1, height: 10 }] },
    timeline: { version: 1, fps: 30, duration: 5, tracks: [] }
  }));
  await page.locator("#open").setInputFiles(malformedPath);
  await page.getByText(/Open failed\./).waitFor();
  if (await page.locator("#canvas rect[data-id]").getAttribute("width") !== "220") {
    throw new Error("Malformed project import replaced the last valid scene.");
  }

  console.log("Browser editor smoke passed: authoring, timeline, project export/open round-trip, and malformed-import preservation.");
} finally {
  await browser.close();
}
