# Structura (`com.structura.app`)

تطبيق أندرويد (Kotlin + Jetpack Compose + Material 3) للنمذجة والتحليل والتصميم الإنشائي بأسلوب قريب من ETABS مع تصدير CSV وحفظ محلي (`STRUCTURA_DATA`).

## مسار العمل
1. ضبط الوحدات (`Metric SI` / `Imperial`) وكود التصميم.
2. الشبكات والطوابق (`Simple Story Data` مع قفل التحويل غير العكسي إلى `Custom`).
3. تعريف المواد والمقاطع (`Concrete`, `Rebar`, `FrameSectionDef`).
4. رسم العقد والعناصر والمساند.
5. توليد تراكيب الأحمال، تشغيل `DirectStiffnessSolver`، التصميم، وتصدير CSV.

## الأكواد المدعومة
- `ACI 318-08`
- `Eurocode 2 (EN 1992-1-1)`
- `British BS 8110` و `British BS EN 1992`
