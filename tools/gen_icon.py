"""
Lures icon candidates on the owner's ComfyUI (DreamShaper XL Turbo): img2img from our own render (keeps the layout)
at two strengths, and text-only. Usage: python3 -I tools/gen_icon.py <render.png> <out_dir>
"""
import json, sys, time, urllib.request, uuid

HOST = "http://192.168.1.121:8188"
SIMPLE = ("cute cartoon isometric game icon, a small floating grass island under a bright blue sky with a few soft clouds, "
          "in the centre a single plain wooden post with a small square wooden cap, glowing yellow sound wave rings radiating out from the top of the post, "
          "exactly one pink blocky pig and exactly one green blocky creeper walking towards the post from either side, "
          "simple composition, few objects, lots of empty space, vibrant saturated colours, soft lighting, polished, voxel style")
PROMPT = ("cute cartoon isometric game icon, minecraft-style blocky diorama on a floating grass block, a wooden post with a square "
          "head and small picture frames, glowing yellow sound waves ringing out from it like a bell, a pink blocky pig and a green "
          "blocky creeper walking towards it looking up at it, bold outlines, vibrant saturated colours, soft lighting, blue sky gradient, "
          "clean, polished, high quality")
NEG = "text, letters, watermark, logo, signature, blurry, realistic, photo, people, face on the post, eyes on the post, totem, character head, extra animals, crowd, many pigs, cluttered, dark, gloomy"

def upload(path):
    boundary = uuid.uuid4().hex
    data = open(path, "rb").read()
    body = (f"--{boundary}\r\nContent-Disposition: form-data; name=\"image\"; filename=\"lures_render.png\"\r\nContent-Type: image/png\r\n\r\n").encode() \
        + data + f"\r\n--{boundary}\r\nContent-Disposition: form-data; name=\"overwrite\"\r\n\r\ntrue\r\n--{boundary}--\r\n".encode()
    req = urllib.request.Request(HOST + "/upload/image", data=body, headers={"Content-Type": f"multipart/form-data; boundary={boundary}"})
    return json.load(urllib.request.urlopen(req))["name"]

def wf(seed, denoise, image=None, prompt=None):
    g = {
        "1": {"class_type": "CheckpointLoaderSimple", "inputs": {"ckpt_name": "DreamShaperXL_Turbo_v2_1.safetensors"}},
        "2": {"class_type": "CLIPTextEncode", "inputs": {"text": prompt or PROMPT, "clip": ["1", 1]}},
        "3": {"class_type": "CLIPTextEncode", "inputs": {"text": NEG, "clip": ["1", 1]}},
        "5": {"class_type": "KSampler", "inputs": {"seed": seed, "steps": 8, "cfg": 2.0, "sampler_name": "dpmpp_sde", "scheduler": "karras",
              "denoise": denoise, "model": ["1", 0], "positive": ["2", 0], "negative": ["3", 0], "latent_image": ["4", 0]}},
        "6": {"class_type": "VAEDecode", "inputs": {"samples": ["5", 0], "vae": ["1", 2]}},
        "7": {"class_type": "SaveImage", "inputs": {"images": ["6", 0], "filename_prefix": "lures_icon"}},
    }
    if image:
        g["8"] = {"class_type": "LoadImage", "inputs": {"image": image}}
        g["4"] = {"class_type": "VAEEncode", "inputs": {"pixels": ["8", 0], "vae": ["1", 2]}}
    else:
        g["4"] = {"class_type": "EmptyLatentImage", "inputs": {"width": 1024, "height": 1024, "batch_size": 1}}
    return g

def post(path, data):
    req = urllib.request.Request(HOST + path, data=json.dumps(data).encode(), headers={"Content-Type": "application/json"})
    return json.load(urllib.request.urlopen(req))

render, out = sys.argv[1], sys.argv[2]
name = upload(render)
jobs = []
mode = sys.argv[3] if len(sys.argv) > 3 else "first"
if mode == "round2":
    for seed in (21, 22, 23):  # our render, a lighter touch, no face on the post
        jobs.append((f"i38_{seed}", post("/prompt", {"prompt": wf(seed, 0.38, name), "client_id": str(uuid.uuid4())})["prompt_id"]))
    for seed in (31, 32, 33, 34, 35, 36):  # floating-island style, simplified, with the lure and its waves
        jobs.append((f"s_{seed}", post("/prompt", {"prompt": wf(seed, 1.0, None, SIMPLE), "client_id": str(uuid.uuid4())})["prompt_id"]))
else:
    for denoise, tag in ((0.45, "i45"), (0.6, "i60")):
        for seed in (7, 8, 9):
            jobs.append((f"{tag}_{seed}", post("/prompt", {"prompt": wf(seed, denoise, name), "client_id": str(uuid.uuid4())})["prompt_id"]))
    for seed in (7, 8, 9):
        jobs.append((f"t_{seed}", post("/prompt", {"prompt": wf(seed, 1.0), "client_id": str(uuid.uuid4())})["prompt_id"]))
for n, pid in jobs:
    for _ in range(180):
        h = json.load(urllib.request.urlopen(f"{HOST}/history/{pid}"))
        if pid in h and h[pid].get("outputs"):
            img = h[pid]["outputs"]["7"]["images"][0]
            open(f"{out}/{n}.png", "wb").write(urllib.request.urlopen(
                f"{HOST}/view?filename={img['filename']}&subfolder={img['subfolder']}&type={img['type']}").read())
            print("saved", n)
            break
        time.sleep(2)
