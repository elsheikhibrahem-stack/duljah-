# دلجة — Expo / EAS

هذه نسخة Expo/React Native متعددة المنصات من تطبيق دلجة. النسخة الأصلية Kotlin/Android ما زالت محفوظة في مجلدات Android الأصلية للمقارنة والنقل التدريجي.

## التشغيل المحلي

```bash
npm install
npx expo start
```

## فحص TypeScript

```bash
npx tsc --noEmit
```

## إعداد EAS

بعد تسجيل الدخول إلى حساب Expo:

```bash
npx eas-cli@latest login
npx eas-cli@latest init
```

لإنشاء APK تجريبي للتثبيت المباشر:

```bash
npx eas-cli@latest build --platform android --profile preview
```

لإنشاء AAB للإرسال إلى Google Play:

```bash
npx eas-cli@latest build --platform android --profile production
```

لإنشاء نسخة iOS للمحاكي:

```bash
npx eas-cli@latest build --platform ios --profile preview
```

ولنسخة iOS لجهاز أو App Store:

```bash
npx eas-cli@latest build --platform ios --profile production
```

يتطلب بناء iOS للحهاز أو المتجر حساب Apple Developer وبيانات التوقيع المناسبة. إعدادات الملفات موجودة في `eas.json`.

## ملاحظات النقل

- تم نقل بيانات الأذكار الأصلية وعددها 94 عنصرًا.
- تم تنفيذ الرئيسية، قارئ الأوراد، العدادات، السبحة، الملاحظات، والإعدادات.
- تم نقل نص سر الأسرار إلى `src/data/sir_al_asrar.txt`.
- شاشة المصحف وسر الأسرار الحالية تمهيدية؛ المرحلة التالية تضيف صور المصحف الـ604 وعارض PDF/الصفحات.
- التخزين المحلي يعتمد AsyncStorage، ويحتاج اختبارًا على Android وiOS مع الضغط السريع وتغير التاريخ.
