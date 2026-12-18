MASTER JOB — အသုံးပြုရန် Source Package
========================================

ဒီ ZIP ထဲမှာ Android Studio Project နဲ့ Netlify တင်နိုင်တဲ့ Website ပါဝင်ပါတယ်။

အရေးကြီး
- ZIP ထဲမှာ AI model (GGUF) မပါပါ။ Model ဖိုင်တွေက အရွယ်အစားကြီးလို့ App ထဲကနေ သီးခြားရွေးထည့်ရပါမယ်။
- Android Offline AI အတွက် llama.cpp ကို Android Studio က CMake build အချိန် GitHub မှ download လုပ်ပါမယ်။
- ပထမဆုံး Build လုပ်ချိန် အင်တာနက်လိုပါတယ်။ Build ပြီး Model ထည့်ပြီးသွားရင် AI inference ကို ဖုန်းပေါ်မှာ offline လုပ်နိုင်ပါတယ်။
- Burmese TTS အသံက ဖုန်းထဲက Android TTS engine/voice pack ပေါ်မူတည်ပါတယ်။ Burmese female/male voice ရှိမရှိ Settings မှာစစ်ပါ။
- Website မှာ WebLLM ကို WebGPU browser ဖြင့် run လုပ်ရန် ကြိုးစားထားပါတယ်။ Model download ပြီးမှ offline cache ဖြင့် အသုံးပြုနိုင်မှုက browser/device ပေါ်မူတည်ပါတယ်။
- Online AI အတွက် API key မလိုဘဲ အမြဲတမ်းအခမဲ့ဖြစ်မယ်လို့ အာမမခံနိုင်ပါ။ ဒီ project က အခပေး API မချိတ်ထားပါ။

Android Build
1. Android Studio နဲ့ android folder ကို Open လုပ်ပါ။
2. Android SDK, NDK 27.0.12077973, CMake တို့ကို install လုပ်ပါ။
3. Gradle Sync ပြီး Build > Build APK(s) ကိုနှိပ်ပါ။
4. APK ကို ဖုန်းမှာ install လုပ်ပါ။
5. App ထဲက “GGUF Model ရွေးရန်” ကိုနှိပ်ပြီး Qwen/Mistral စတဲ့ GGUF model ဖိုင်ကို ရွေးပါ။
6. Model load ပြီးမှ စာမေးပြီး AI ကို စမ်းပါ။

Website
1. website folder ကို Netlify Drop ထဲတင်ပါ: https://app.netlify.com/drop
2. Netlify မှာ Website folder ကို upload လုပ်ပါ။
3. WebLLM သုံးဖို့ Chrome/Edge WebGPU support လိုနိုင်ပါတယ်။ “AI စတင်ရန်” ကိုနှိပ်ပြီး model download ပြီးစီးအောင်စောင့်ပါ။

သတိပြုရန်
ဒီ ZIP သည် source project ဖြစ်ပြီး ဒီပတ်ဝန်းကျင်မှာ Android SDK/NDK မရှိသဖြင့် APK ကို ဒီနေရာကနေ build/test မလုပ်ထားပါ။
