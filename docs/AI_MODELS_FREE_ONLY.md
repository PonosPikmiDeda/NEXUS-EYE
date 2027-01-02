# NEXSUS VISION — Free AI and Local Qwen Guide

Last reviewed: 2027-01-02. Provider model availability and quotas can change; always verify the provider's current model/limits page before selecting a model.

## Non-negotiable policy: FREE ONLY

- Never add a payment method or purchase credits for this setup.
- OpenRouter: use `openrouter/free` or a model ID explicitly ending in `:free`. Never add paid fallback models. Do not enable paid add-ons (web search, PDF parsing, moderation/alignment plugins, Fusion, Armor).
- Groq: stay on Free plan. Choose a model only after confirming it appears under Free Plan Limits for the account. Do not upgrade to Developer tier.
- If a provider returns 402, 429, authentication failure, quota exhaustion, or network error, do not try a paid model. Use the other verified free provider or local model.
- Local inference is the offline fallback.
- Never put API keys in GitHub, source code, logs, screenshots, or Notion. Keep them encrypted in Android Keystore.
- A zero-cost API provider can still collect request data; do not send private files or secrets unless the provider's data policy is understood.

## OpenRouter setup

1. Open https://openrouter.ai/ and create an account.
2. Do not buy credits and do not add a payment method.
3. Create an API key at https://openrouter.ai/keys.
4. In NEXSUS VISION choose OpenRouter.
5. Recommended model field: `openrouter/free` (the Free Models Router selects from currently available free models), or a specific catalog model with `:free` suffix.
6. Do not list paid models in fallback arrays. OpenRouter explicitly warns that a paid fallback will be billed even if the primary model is free.
7. Test with a harmless message. Check the response model and provider activity log.

Official instructions:
- Free Models Router: https://openrouter.ai/docs/guides/routing/routers/free-router
- Free model variant: https://openrouter.ai/docs/guides/routing/model-variants/free
- Model fallbacks and billing warning: https://openrouter.ai/docs/guides/routing/model-fallbacks
- Current free model catalog: https://openrouter.ai/collections/free-models
- API keys: https://openrouter.ai/keys

## Groq Free setup

1. Open https://console.groq.com/ and create an account.
2. Stay on the Free plan. Do not add a payment method or upgrade to Developer.
3. Create an API key in the console.
4. In NEXSUS VISION use endpoint `https://api.groq.com/openai/v1`.
5. Select a model only after checking the Free Plan Limits table for your account. The model catalog's paid pricing table is not proof that a model is free.
6. If the account returns 429 or the free quota is exhausted, route to local Qwen; do not upgrade.

Official instructions:
- Quickstart and API endpoint: https://console.groq.com/docs/quickstart
- Supported models: https://console.groq.com/docs/models
- Rate limits (switch to Free Plan Limits): https://console.groq.com/docs/rate-limits
- Billing FAQ / tier changes: https://console.groq.com/docs/billing-faqs

## Local Qwen on Xiaomi Pad 8 Pro

Important: the Qwen app already installed on the tablet is a separate app. Installing it does not automatically give NEXUS access to its chat history, account session, or model weights. NEXUS can launch the Qwen app; direct in-app inference requires a local runtime and a compatible GGUF model.

Recommended technical path:
1. Start with a small Qwen GGUF model (begin with 0.6B or 1.7B Qwen3 instruct GGUF; test memory, speed, heat and quality before trying larger models).
2. Store the model in app-managed storage or use Android's Storage Access Framework to let the user select the GGUF file.
3. Integrate llama.cpp's Android binding / native library. Load the GGUF in the app, send prompts through its inference engine, and stream generated tokens to the chat.
4. Start CPU-compatible first; investigate Adreno OpenCL only after the baseline works. GPU driver/runtime compatibility must be tested on this exact HyperOS build.
5. Do not bundle multi-gigabyte model weights inside the APK. Download only after the user confirms the model, size, source and storage requirement.
6. When airplane mode is enabled, force the Local provider. Never send requests to OpenRouter or Groq.

Official instructions:
- Qwen3 project and model documentation: https://github.com/QwenLM/Qwen3
- Qwen GGUF with llama.cpp: https://github.com/QwenLM/Qwen3/blob/main/docs/source/run_locally/llama.cpp.md
- Qwen3 0.6B model card: https://huggingface.co/Qwen/Qwen3-0.6B
- llama.cpp Android binding: https://github.com/ggml-org/llama.cpp/blob/master/docs/android.md
- llama.cpp Android build instructions: https://github.com/ggml-org/llama.cpp/blob/master/docs/build.md
- llama.cpp OpenCL / Adreno notes: https://github.com/ggml-org/llama.cpp/blob/master/docs/backend/OPENCL.md

## Model selection advice

- Qwen 0.6B GGUF: smallest initial smoke test; simple offline commands and short conversations.
- Qwen 1.7B GGUF: next candidate if memory and latency are acceptable.
- Qwen 4B-class GGUF: evaluate only after measuring available RAM, context size, temperature and tokens/second.
- Q4 quantization is a practical starting point, but actual file sizes vary by checkpoint and quantization. Verify the exact GGUF file size before downloading.

## NEXSUS VISION cat visual-detail specification

- Silhouette: clear cat head with two distinct triangular ears, softly rounded cheeks, visible neck/chest and small paws.
- Face: layered iris/pupil, eye glints, small nose, curved mouth, whiskers and optional cheek blush.
- Motion: independent blinking, subtle breathing/bobbing, gaze drift, ear twitch, tail sway, idle yawn and mood-specific expression.
- Personality states: idle, curious, happy, sleepy, irritated, listening, thinking, speaking, surprised and error.
- Hologram: restrained outline glow, scan accents and drag bubble; preserve legibility at small overlay sizes.
- Performance: reuse Paint objects, avoid allocations in onDraw, pause high-frequency redraw when hidden, and test battery/thermal behavior on the tablet.
- Appearance: all detail colors derive from selected PetTheme; accessories remain optional and independently switchable.

## Implementation status

This document is the implementation guide and acceptance checklist. It does not claim that local GGUF inference, OpenCL acceleration, Groq free-plan enforcement, or every cat animation is already implemented. Those require code changes and physical-device tests.