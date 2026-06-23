# IpakMarket — To'liq Texnik Spetsifikatsiya (Frontend + Backend + DB)

Bu hujjat ikki qismdan iborat: birinchi qismda siz tuzgan **frontend UI/UX dizayni** to'liq saqlangan holda keltirilgan, ikkinchi qismda esa har bir bo'limga mos **backend mantiq va ma'lumotlar bazasi tuzilishi** berilgan. Qism raqamlari ikki tomonda bir xil bo'lgani uchun, masalan frontenddagi "3-QISM"ni backenddagi "3-QISM" bilan to'g'ridan-to'g'ri solishtirib o'qish mumkin.

---

# I-QISM — FRONTEND UI/UX DIZAYNI

## 1-QISM: Bosh sahifaning eng tepasi (Header & Navigation)

Bu qism foydalanuvchi saytga kirganda birinchi bo'lib ko'radigan va sayt bo'ylab harakatlanishini ta'minlaydigan eng muhim blokdir.

- **Geo-lokatsiya va Til paneli (Utility Bar):** Saytning eng yuqori qismidagi ingichka chiziq. Bu yerda chapda shahar nomi (masalan, "Toshkent"), o'ngda esa til ("O'zbekcha / Ruscha") joylashgan. UI qoidasi: shrift o'lchami kichik (12-14px) va rangi och kulrang bo'ladi. Maqsad — asosiy e'tiborni tortmaslik, lekin kerak bo'lganda oson topilishi.
- **Logotip va Katalog kombinatsiyasi:** Logotip chap tomonda joylashadi va uning ustiga bosganda sayt har doim Bosh sahifaga qaytadi. "Katalog" tugmasi brendning asosiy olovrang (apelsin) rangida, ichida "gamburger" (uchta chiziqcha) ikonkani saqlaydi. Ustiga bosilganda hamma toifalar (kategoriyalar) yirik menyu shaklida silliq pastga ochiladi.
- **Aqlli Qidiruv satri (Search Bar):** Markazdagi eng katta va keng maydon. UI qoidasi: fon rangi oq yoki juda och kulrang, ichida esa "Mahsulotlar bo'ylab izlash" degan och matn (placeholder) turadi. O'ng tomonida ko'k yoki olovrang "Izlash" tugmasi (Lupa ikonki bilan) joylashadi. Ustiga yozishni boshlaganda pastga to'g'ri keluvchi variantlar ro'yxati ochilishi shart.
- **Xizmatlar va Shaxsiy kabinet bloki:** O'ng tomonda joylashgan 4 ta tugma: "Sevimlilar" (Yurakcha), "Taqqoslash" (Grafik ustunlari), "Savatcha" (Arvohcha/Savat) va "Kirish" (Odamcha ikonka). UI qoidasi: ikonkalar tepada, ularning nomi esa pastida kichik shriftda yoziladi. Savatchaga mahsulot qo'shilganda, uning tepasida qizil rangda aylana ichida mahsulot soni (masalan: 1) paydo bo'ladi.

## 2-QISM: Rag'batlantirish bo'limi (Hero & Category Section)

Xaridorning diqqatini ushlab turish va uni chegirmalar bilan qiziqtirish uchun xizmat qiladi.

- **Katta Slayder (Banner):** Sahifa markazidagi eng katta vizual rasm. UI/UX qoidasi: banner burchaklari biroz yumshatilgan (border-radius: 12px yoki 16px). Uning ichidagi matnlar juda katta va oson o'qiladigan bo'lishi kerak. Bannerning ikki chetida oq rangli doira ichida chapga va o'ngga ko'rsatgich (strelka) tugmalari bo'ladi, ular orqali rasmlarni qo'lda o'tkazish mumkin.
- **3D Toifalar bloki (Grid Categories):** Banner ostidagi 6 ta teng bo'lingan to'rtburchak bloklar. UI qoidasi: har bir blokning foni juda och kulrang yoki pastel ranglarda bo'ladi. Ularning ichida matn tepada, o'ng pastki burchagida esa chiroyli 3D rasm (shlyapa, o'yinchoq, divan) joylashadi. Ustiga sichqoncha olib borilganda (Hover) blok biroz kattalashadi yoki yuqoriga ko'tariladi.

## 3-QISM: Mahsulot Kartochkasi Dizayni (Product Card)

Bu har bir mahsulot alohida ko'rinib turadigan kichik to'rtburchak qutichadir. Tizimda eng ko'p takrorlanadigan element hisoblanadi.

- **Rasm maydoni:** Kartochkaning yuqori 60% qismini egallaydi. Rasm mutlaqo toza oq fonda bo'lishi shart.
- **Stikerlar (Badges):** Rasmning chap yoki o'ng yuqori burchagida yorqin rangli kichik to'rtburchaklar joylashadi. Masalan: to'q sariq fonda "-30%" (chegirma) yoki yashil fonda "Yangi".
- **Matn va Narx qismi:** Nomi qora rangda, oddiy shriftda yoziladi (maksimal 2 qator, sig'magani "..." bo'lib berkinadi). Reyting nomi ostida kichik sarg'ish yulduzchalar va qavs ichida sharhlar soni bilan ko'rsatiladi, masalan: "4.8 (212)". Narx eng ko'zga ko'rinadigan qism: yangi narx katta va to'q qora shriftda ("298 000 so'm"), agar chegirma bo'lsa, uning ostida yoki yonida eski narx ustidan chizilgan holatda och kulrang shriftda yoziladi ("350 000 so'm").
- **Savatchaga qo'shish tugmasi:** Kartochkaning eng pastki o'ng burchagida kichik savat ikonki shaklida bo'ladi. Uni bosganda ikonka yashil rangga yoki "Qo'shildi" matniga o'zgaradi.

## 4-QISM: Ichki Sahifalar Tuzilishi (Inner Pages)

**A. Mahsulotning shaxsiy sahifasi (Product Detail Page)** — foydalanuvchi biror mahsulot ustiga bosganda ochiladigan to'liq ma'lumotlar sahifasi. U 3 ta asosiy ustunga (kolonkaga) bo'linadi:

- **Chap ustun (Media):** mahsulotning katta asosiy rasmi va uning ostida yoki yonida mayda rasmlar galereyasi (thumbnails). Mayda rasmlar ustiga bosilganda katta rasm o'zgaradi.
- **Markaziy ustun (Ma'lumot):** mahsulot nomi (katta shriftda), brendi, qisqacha xarakteristikasi (o'lchami, rangi, xotirasi) va yetkazib berish shartlari.
- **O'ng ustun (Xarid bloki - Sticky Box):** alohida ajralib turuvchi quti. Ichida tovar narxi, muddatli to'lov variantlari (masalan: "32 000 so'm/oyiga") va ikkita katta tugma: olovrangda "Savatchaga qo'shish" va oq fonda "Bir bosishda sotib olish".

**B. Filtrlar va Katalog sahifasi (Category/Filter Page)** — asosan ikki qismdan iborat:

- **Chap yon panel (Sidebar):** narxni belgilash uchun tortiladigan chizgich (Range Slider), brendlar ro'yxati (Checkbox-gumbazchalar bilan) va boshqa xususiyatlar. Xaridor keraklisini belgilaganda sahifa qotmasdan silliq yangilanadi.
- **Asosiy qism (Grid):** tanlangan toifaga tegishli mahsulot kartochkalari 4 tadan bo'lib chiroyli qator shaklida tiziladi.

## 5-QISM: Ranglar va Animatsiyalar Qoidalari

- **Asosiy vizual qoida (Clean Design):** saytda hech qanday ortiqcha chiziqlar, to'q fonlar yoki yaltiraydigan elementlar bo'lmasligi kerak. Hamma narsa havodor, elementlar orasida masofa (Margin/Padding) keng bo'lishi lozim.
- **Animatsiya silliqligi (Transition):** saytdagi har bir tugmacha ustiga sichqoncha kelganda uning rangi birdaniga emas, balki 0.2 yoki 0.3 soniya ichida silliq o'zgarishi kerak (`transition: all 0.3s ease`).

## 6-QISM: Savatcha Sahifasi (Cart Page)

Foydalanuvchi sotib olmoqchi bo'lgan mahsulotlarini tekshiradigan, ularning sonini o'zgartiradigan yoki keraksizlarini o'chiradigan oraliq sahifa. U 2 ta ustundan iborat bo'ladi:

- **Chap ustun (Mahsulotlar ro'yxati):** har bir qo'shilgan mahsulot keng qator (gorizontal kartochka) shaklida chiqadi. UI qoidasi: chapda mahsulot rasmi, markazda nomi va qisqa xarakteristikasi, o'ngda esa narxi va miqdorni o'zgartiruvchi hisoblagich (Counter: `-` `1` `+`) joylashadi. UX qoidasi: har bir qatorning chetida o'chirish (Savat yoki X belgisi) tugmasi bo'ladi. Uni bosganda sahifa qayta yuklanmasdan (AJAX orqali) mahsulot silliq o'chib ketishi va umumiy summa avtomat yangilanishi shart.
- **O'ng ustun (Buyurtma xulosasi - Sticky Summary):** ekran bilan birga siljiydigan ixcham quti. UI qoidasi: ichida mahsulotlarning umumiy soni, jami narxi, chegirma miqdori va yakuniy to'lov summasi aniq yoziladi. UX qoidasi: eng pastida yorqin olovrangda katta "Buyurtmani rasmiylashtirish" tugmasi joylashadi.

## 7-QISM: Buyurtmani Rasmiylashtirish (Checkout Page)

Xaridor pul to'lashdan oldin o'z ma'lumotlarini kiritadigan, saytning konversiyasiga ta'sir qiluvchi eng mas'uliyatli va eng sodda bo'lishi kerak bo'lgan sahifa.

- **1-Blok: Shaxsiy ma'lumotlar:** telefon raqami va Ism-familiya kiritiladigan maydonlar (Inputs). UX qoidasi: telefon raqami formati avtomat yoziladi (`+998 (__)-___-__-__`). Agar foydalanuvchi tizimga kirgan bo'lsa, bu ma'lumotlar avtomat to'lib turadi.
- **2-Blok: Yetkazib berish usuli:** 2 ta yirik tugma (Radio-card) shaklida bo'ladi: "Kuryer orqali manzilga" yoki "Topshirish punktidan olib ketish (Pivz)". UX qoidasi: "Kuryer" tanlanganda viloyat, shahar va uy manzilini kiritish maydonlari ochiladi. "Topshirish punkti" tanlanganda esa interaktiv xarita yoki yaqin atrofdagi punktlar ro'yxati paydo bo'ladi.
- **3-Blok: To'lov turi:** to'lov variantlari logotiplari bilan chiroyli bloklarda beriladi: "Naqd pul / Terminal", "Click", "Payme" va "Turon Muddatli To'lov".
- **4-Blok: Yakuniy tasdiqlash:** sahifaning o'ng chetida xarid qilinayotgan tovarlar ro'yxati qisqacha ko'rinib turadi va pastida "Buyurtmani tasdiqlash" tugmasi bo'ladi. Ustiga bosilganda muvaffaqiyatli xarid oynasi (Success Page) ochiladi.

## 8-QISM: Foydalanuvchi Shaxsiy Kabineti (User Profile)

Doimiy xaridorlar o'z buyurtmalarini kuzatishi va sozlamalarini boshqarishi uchun xizmat qiladigan yopiq bo'lim.

- **Chap yon menyu (Navigation Sidebar):** quyidagi bo'limlardan iborat vertikal menyu: "Buyurtmalarim" (Savat ikonki bilan), "Turon Hamyon / Bonuslar" (Karta ikonki bilan), "Sozlamalar" (Shesternya ikonki bilan), "Chiqish" (Eshik va strelka ikonki bilan — rangi qizil yoki och kulrang).
- **Asosiy oyna (Mening buyurtmalarim):** xaridor ilgari sotib olgan yoki hozir yo'lda kelayotgan mahsulotlar ro'yxati. UX qoidasi: har bir buyurtma alohida blokda bo'lib, uning holati (Status) yorqin ranglarda ko'rsatiladi. Masalan: "Kutilmoqda" (sariq), "Yetkazilmoqda" (ko'k), "Yetkazib berildi" (yashil) yoki "Bekor qilindi" (qizil).

## 9-QISM: Sahifaning Eng Pastki Qismi (Footer)

Saytning barcha sahifalarida eng tagida ko'rinib turadigan, ishonchlilik va huquqiy ma'lumotlarni jamlagan to'q kulrang yoki qora fondagi keng blok.

- **1-ustun (Brend va aloqa):** "Turon Market" logotipi, qisqacha shior, aloqa telefoni (`+998 98 007 67 07`) va elektron pochta manzili. Ostida ijtimoiy tarmoqlar (Telegram, Instagram, YouTube) ikonkalari joylashadi.
- **2-ustun (Xaridorlarga):** "Qanday buyurtma qilish kerak?", "Yetkazib berish va to'lov", "Mahsulotni qaytarish" kabi foydali linklar ro'yxati.
- **3-ustun (Kompaniya):** "Biz haqimizda", "Bo'sh ish o'rinlari", "Hamkorlik dasturi" va "Ommaviy oferta (Shartnoma)".
- **4-ustun (Ilovalar va To'lov tizimlari):** Google Play va App Store tugmalari (App Badges) hamda qabul qilinadigan to'lov tizimlari (Visa, MasterCard, Click, Payme) kichik logotiplari.
- **Eng tagidagi chiziq (Copyright):** "© 2026 Turonmarket.uz. Barcha huquqlar himoyalangan." matni kichik shriftda yoziladi.

---

# II-QISM — BACKEND VA MA'LUMOTLAR BAZASI ARXITEKTURASI

Quyida yuqoridagi har bir frontend bo'limi ortida qanday backend mantiq va ma'lumotlar bazasi jadvallari turishi kerakligi tasvirlangan. Qism raqamlari frontend qismlariga mos keladi.

## Texnologiya tanlovi bo'yicha tavsiya

Loyiha hajmi (katalog, savat, buyurtma, to'lov, shaxsiy kabinet) o'rta darajadagi e-commerce platformasiga to'g'ri keladi. Tavsiya etiladigan stack:

- **Backend tili/freymvork:** Node.js + NestJS (yoki Express) — tez ishlab chiqish va katta community uchun; muqobil variant — Laravel (PHP) yoki Spring Boot (Java), agar jamoada shu tajriba bo'lsa.
- **Asosiy ma'lumotlar bazasi:** PostgreSQL — relyatsion bog'lanishlar (mahsulot–toifa–buyurtma) ko'p bo'lgani uchun eng mos.
- **Tezkor kesh va savat:** Redis — mehmon foydalanuvchi savati, sessiyalar, qidiruv autokomplit keshini saqlash uchun.
- **Qidiruv (ixtiyoriy, trafik o'sganda):** Elasticsearch/Meilisearch — "Aqlli qidiruv satri" uchun tezkor va xato-bardosh qidiruv.
- **Fayl/rasm saqlash:** S3-uyg'un object storage + CDN (mahsulot rasmlari, banner rasmlari uchun).
- **To'lov integratsiyalari:** Click, Payme, Turon Bank (muddatli to'lov) API/webhook.
- **SMS xizmati:** Eskiz.uz yoki Play Mobile — telefon raqamini tasdiqlash (OTP) uchun.

## 1-QISM: Foydalanuvchilar, Geo-lokatsiya va Til (Header & Auth)

Frontenddagi geo-lokatsiya paneli, "Kirish" tugmasi va Shaxsiy kabinet uchun asos.

### Jadvallar

**users**

| Ustun | Tur | Izoh |
|---|---|---|
| id | UUID/PK | Foydalanuvchi identifikatori |
| full_name | varchar | Ism-familiya |
| phone | varchar, unique | Asosiy kirish identifikatori (+998...) |
| email | varchar, unique, nullable | Ixtiyoriy |
| password_hash | varchar, nullable | Parol orqali kirish tanlansa |
| role | enum(customer, admin, manager) | Ruxsat darajasi |
| preferred_language | enum(uz, ru) | Til paneli tanlovi |
| is_phone_verified | boolean | OTP tasdiqlangani |
| created_at / updated_at | timestamp | |

**addresses**

| Ustun | Tur | Izoh |
|---|---|---|
| id | PK | |
| user_id | FK → users | |
| region, city, street, house | varchar | Kuryer yetkazib berish uchun |
| is_default | boolean | Checkoutda avtomat tanlanadi |

**otp_codes**

| Ustun | Tur | Izoh |
|---|---|---|
| id | PK | |
| phone | varchar | |
| code | varchar | 4–6 xonali kod |
| expires_at | timestamp | Odatda 2–5 daqiqa |
| is_used | boolean | |

### API endpointlari

- `POST /auth/send-otp` — telefon raqamiga kod yuborish
- `POST /auth/verify-otp` — kodni tekshirish va token (access + refresh JWT) qaytarish
- `POST /auth/login` — parol orqali kirish (agar parol o'rnatilgan bo'lsa)
- `GET /auth/me` — joriy foydalanuvchi ma'lumotlari (Shaxsiy kabinetni avtomat to'ldirish uchun)
- `GET /geo/cities` — Utility bar uchun shaharlar ro'yxati (foydalanuvchi IP yoki tanlovi bo'yicha)
- `GET /addresses`, `POST /addresses`, `PUT /addresses/:id`, `DELETE /addresses/:id`

## 2-QISM: Katalog, Banner va Toifalar (Hero & Category Section)

Katta slayder va 6 ta 3D toifa bloki uchun.

### Jadvallar

**categories**

| Ustun | Tur | Izoh |
|---|---|---|
| id | PK | |
| parent_id | FK → categories, nullable | Ichma-ich toifalar uchun ("Katalog" menyusi) |
| name_uz, name_ru | varchar | Ikki tilda nom |
| slug | varchar, unique | URL uchun |
| icon_3d_url | varchar | Grid bloklardagi 3D rasm |
| display_order | integer | Tartiblash |
| is_active | boolean | |

**banners**

| Ustun | Tur | Izoh |
|---|---|---|
| id | PK | |
| image_url | varchar | |
| title, link_url | varchar | Bosilganda yo'naltiriladigan sahifa |
| display_order | integer | |
| start_date, end_date | timestamp | Vaqtga bog'liq aksiyalar uchun |
| is_active | boolean | |

### API endpointlari

- `GET /categories/tree` — "Katalog" tugmasidagi to'liq menyu (ichma-ich struktura)
- `GET /categories/home-grid` — Bosh sahifadagi 6 ta toifa bloki
- `GET /banners/active` — joriy faol bannerlar ro'yxati

## 3-QISM: Mahsulot Kartochkasi va Mahsulot Sahifasi

Eng ko'p ishlatiladigan blok — narx, chegirma, reyting, sevimlilar va savatchaga qo'shish mantiqi shu yerda.

### Jadvallar

**products**

| Ustun | Tur | Izoh |
|---|---|---|
| id | PK | |
| category_id | FK | |
| brand_id | FK, nullable | |
| sku | varchar, unique | Ichki kod |
| name | varchar | Kartochka va sahifa nomi |
| slug | varchar, unique | |
| description | text | Mahsulot sahifasidagi to'liq tavsif |
| characteristics | JSONB | Rang, o'lcham, xotira kabi xususiyatlar |
| price | numeric | Joriy (yangi) narx |
| old_price | numeric, nullable | Chegirmagacha bo'lgan narx |
| discount_percent | integer, nullable | Stiker uchun hisoblanadi yoki saqlanadi |
| stock_quantity | integer | Qoldiq |
| rating_avg | numeric | Reyting (4.8 kabi), trigger orqali yangilanadi |
| reviews_count | integer | (212) qiymati |
| is_new | boolean | "Yangi" stikeri |
| is_active | boolean | |
| created_at | timestamp | |

**product_images**

| Ustun | Tur | Izoh |
|---|---|---|
| id | PK | |
| product_id | FK | |
| image_url | varchar | |
| is_main | boolean | Kartochkada ko'rinadigan asosiy rasm |
| display_order | integer | Mahsulot sahifasidagi mayda rasmlar (thumbnails) tartibi |

**product_variants** (rang, o'lcham kabi tanlovlar uchun)

| Ustun | Tur | Izoh |
|---|---|---|
| id | PK | |
| product_id | FK | |
| attribute_name | varchar | masalan "rang" |
| attribute_value | varchar | masalan "qora" |
| price_diff | numeric | Asosiy narxga qo'shimcha/ayirma |
| stock_quantity | integer | Variant bo'yicha alohida qoldiq |

**reviews**

| Ustun | Tur | Izoh |
|---|---|---|
| id | PK | |
| product_id | FK | |
| user_id | FK | |
| rating | integer (1-5) | |
| comment | text, nullable | |
| created_at | timestamp | |

**favorites** / **comparisons**

| Ustun | Tur | Izoh |
|---|---|---|
| id | PK | |
| user_id | FK | |
| product_id | FK | |
| created_at | timestamp | |

### API endpointlari

- `GET /products` — filtr, narx oralig'i, brend, saralash parametrlari bilan (Katalog/Filtr sahifasi uchun)
- `GET /products/:slug` — Mahsulot sahifasi uchun to'liq ma'lumot
- `GET /products/search?q=` — Qidiruv satri uchun, autokomplit natijalari bilan
- `POST /products/:id/reviews` — sharh qo'shish (rating_avg avtomat qayta hisoblanadi)
- `POST /favorites/:productId` / `DELETE /favorites/:productId`
- `POST /comparisons/:productId` / `DELETE /comparisons/:productId`
- `GET /favorites`, `GET /comparisons` — Shaxsiy kabinet va header ikonkalari uchun

## 4-QISM: Ichki Sahifalar — Filtr va Mahsulot Sahifasi mantig'i

Bu alohida jadval talab qilmaydi, lekin backendda samarali filtr logikasi kerak:

- `GET /products` so'rovi `category_id`, `brand_ids[]`, `price_min`, `price_max`, `attributes[rang]=qora` kabi parametrlarni qabul qiladi.
- Har bir filtr o'zgarganda frontend AJAX so'rov yuboradi (sahifa qotmasdan yangilanishi shu orqali ta'minlanadi), backend esa indekslangan ustunlar (category_id, price, brand_id) orqali tez javob qaytaradi.
- Brendlar ro'yxati va narx oralig'i (min/max) `GET /categories/:id/filters` endpointi orqali oldindan hisoblab beriladi, shunda checkbox va range slider to'g'ri qiymatlar bilan to'ladi.
- Mahsulot sahifasidagi muddatli to'lov ko'rsatkichi ("32 000 so'm/oyiga") `installment_plans` jadvalidagi hisob-kitob asosida `GET /products/:slug` javobida tayyor holda qaytariladi.

## 5-QISM: Ranglar va Animatsiyalar — Frontend tomon, backendga ta'siri yo'q

Bu qism sof vizual qoidalar (rang, transition) bo'lgani uchun ma'lumotlar bazasi yoki API talab qilmaydi — to'liq CSS/frontend darajasida amalga oshiriladi.

## 6-QISM: Savatcha (Cart Page)

### Jadvallar

**carts**

| Ustun | Tur | Izoh |
|---|---|---|
| id | PK | |
| user_id | FK, nullable | Ro'yxatdan o'tgan foydalanuvchi uchun |
| session_id | varchar, nullable | Mehmon (guest) foydalanuvchi uchun, cookie orqali |
| created_at | timestamp | |

**cart_items**

| Ustun | Tur | Izoh |
|---|---|---|
| id | PK | |
| cart_id | FK | |
| product_id | FK | |
| variant_id | FK, nullable | |
| quantity | integer | Counter (`-` `1` `+`) qiymati |
| price_snapshot | numeric | Qo'shilgan paytdagi narx |

### Muhim biznes-mantiq

- Mehmon foydalanuvchi savatchasi `session_id` bilan saqlanadi; u tizimga kirganda (login) shu savat avtomat `user_id`ga bog'lanadi (cart merge).
- Mahsulot o'chirilganda (`DELETE /cart/items/:id`) backend faqat shu yozuvni o'chiradi va yangilangan `total`, `discount`, `final_amount` qiymatlarini bitta javobda qaytaradi — shu orqali frontend AJAX bilan sahifani qayta yuklamasdan summani yangilaydi.
- Miqdor `stock_quantity`dan oshib ketmasligi backend tomonida tekshiriladi.

### API endpointlari

- `GET /cart` — joriy savat (jami summa, chegirma, yakuniy summa bilan)
- `POST /cart/items` — mahsulot qo'shish
- `PATCH /cart/items/:id` — miqdorni o'zgartirish
- `DELETE /cart/items/:id` — o'chirish

## 7-QISM: Buyurtmani Rasmiylashtirish (Checkout Page)

### Jadvallar

**pickup_points** (Topshirish punktlari)

| Ustun | Tur | Izoh |
|---|---|---|
| id | PK | |
| name, region, city, address | varchar | |
| latitude, longitude | numeric | Interaktiv xarita uchun |
| working_hours | varchar | |

**orders**

| Ustun | Tur | Izoh |
|---|---|---|
| id | PK | |
| order_number | varchar, unique | Foydalanuvchiga ko'rsatiladigan raqam |
| user_id | FK | |
| status | enum(pending, processing, shipped, delivered, cancelled) | "Kutilmoqda / Yetkazilmoqda / Yetkazib berildi / Bekor qilindi" holatlari |
| delivery_method | enum(courier, pickup) | |
| delivery_address_id | FK → addresses, nullable | Kuryer tanlanganda |
| pickup_point_id | FK → pickup_points, nullable | Pivz tanlanganda |
| payment_method | enum(cash, click, payme, turon_installment) | |
| payment_status | enum(unpaid, paid, failed) | |
| total_amount | numeric | Chegirmasiz jami |
| discount_amount | numeric | |
| final_amount | numeric | Yakuniy to'lanadigan summa |
| created_at | timestamp | |

**order_items**

| Ustun | Tur | Izoh |
|---|---|---|
| id | PK | |
| order_id | FK | |
| product_id | FK | |
| product_name_snapshot | varchar | Kelajakda mahsulot nomi o'zgarsa ham buyurtma tarixi to'g'ri qolishi uchun |
| price_snapshot | numeric | Buyurtma paytidagi narx |
| quantity | integer | |

**installment_plans** (Turon Muddatli To'lov)

| Ustun | Tur | Izoh |
|---|---|---|
| id | PK | |
| order_id | FK | |
| provider | varchar | "Turon Bank" |
| months | integer | Muddat (oy) |
| monthly_payment | numeric | Mahsulot sahifasidagi "32 000 so'm/oyiga" qiymati shu hisobda chiqariladi |

**payments**

| Ustun | Tur | Izoh |
|---|---|---|
| id | PK | |
| order_id | FK | |
| provider | enum(click, payme, turon) | |
| transaction_id | varchar | To'lov tizimidan kelgan ID |
| amount | numeric | |
| status | enum(pending, success, failed) | |
| paid_at | timestamp, nullable | |

### API endpointlari va oqim

1. `POST /checkout/preview` — savatdan tovarlarni olib, yetkazib berish/chegirma hisobini oldindan ko'rsatish (4-blokdagi qisqacha ro'yxat uchun).
2. `POST /orders` — buyurtmani yaratish: shaxsiy ma'lumot, yetkazib berish usuli va to'lov turini qabul qiladi, `orders` va `order_items` yozuvlarini yaratadi, savatni bo'shatadi.
3. To'lov turiga qarab:
   - `cash` tanlansa — buyurtma `processing` holatiga o'tadi, to'lov yetkazib berishda amalga oshadi.
   - `click`/`payme` tanlansa — backend mos provayder API orqali to'lov sahifasiga yo'naltiruvchi link qaytaradi, so'ng provayder **webhook** orqali (`POST /webhooks/click`, `POST /webhooks/payme`) to'lov natijasini yuboradi, backend imzo (signature)ni tekshirib `payments` va `orders.payment_status`ni yangilaydi.
   - `turon_installment` tanlansa — `installment_plans` yozuvi yaratiladi va Turon API orqali tasdiqlash so'rovi yuboriladi.
4. Muvaffaqiyatli to'lovdan keyin frontend "Success Page"ni `GET /orders/:id` javobi asosida ko'rsatadi.

## 8-QISM: Foydalanuvchi Shaxsiy Kabineti (User Profile)

### Jadvallar

**bonus_wallets**

| Ustun | Tur | Izoh |
|---|---|---|
| id | PK | |
| user_id | FK | |
| balance | numeric | "Turon Hamyon / Bonuslar" balansi |

**bonus_transactions**

| Ustun | Tur | Izoh |
|---|---|---|
| id | PK | |
| wallet_id | FK | |
| amount | numeric | Musbat (qo'shilgan) yoki manfiy (sarflangan) |
| reason | varchar | masalan "Buyurtma uchun bonus" |
| created_at | timestamp | |

**notifications**

| Ustun | Tur | Izoh |
|---|---|---|
| id | PK | |
| user_id | FK | |
| type | varchar | masalan "order_status_changed" |
| message | varchar | |
| is_read | boolean | |
| created_at | timestamp | |

### API endpointlari

- `GET /profile/orders` — "Buyurtmalarim" ro'yxati, statuslar bilan
- `GET /profile/orders/:id` — bitta buyurtma tafsiloti
- `GET /profile/wallet` — bonus balansi va tranzaksiyalar tarixi
- `PUT /profile/settings` — ism, telefon, parolni yangilash
- `POST /auth/logout` — refresh tokenni bekor qilish

Buyurtma holati (`status`) o'zgarganda (admin panel orqali yoki yetkazib berish tizimidan webhook kelganda) backend avtomat `notifications` yozuvi yaratadi, shunda foydalanuvchi "Yetkazilmoqda" yoki "Yetkazib berildi" holatidan xabardor bo'ladi.

## 9-QISM: Footer va Statik Kontent

Footerdagi "Qanday buyurtma qilish kerak?", "Biz haqimizda", "Ommaviy oferta" kabi sahifalar har safar kod yozib emas, balki ma'lumotlar bazasidan boshqariladi.

### Jadvallar

**static_pages**

| Ustun | Tur | Izoh |
|---|---|---|
| id | PK | |
| slug | varchar, unique | masalan "ommaviy-oferta" |
| title | varchar | |
| content | text/HTML | |
| updated_at | timestamp | |

**company_settings** (key-value, sayt sozlamalari uchun)

| Ustun | Tur | Izoh |
|---|---|---|
| key | varchar, PK | masalan "contact_phone", "social_telegram" |
| value | varchar | |

### API endpointlari

- `GET /pages/:slug` — footer linklaridan biriga bosilganda kontentni olish
- `GET /settings/footer` — telefon, email, ijtimoiy tarmoq linklari, to'lov tizimlari logotiplari ro'yxatini bitta so'rovda qaytaradi (1-ustundagi telefon, 4-ustundagi to'lov tizimlari logolari shu yerdan keladi)

---

# III-QISM — UMUMIY BIZNES-MANTIQ, XAVFSIZLIK VA PERFORMANCE

Bu qism barcha bo'limlarga tegishli umumiy qoidalarni jamlaydi.

### Asosiy biznes qoidalari

- **Narx o'zgarmasligi:** `order_items.price_snapshot` orqali buyurtma yaratilgan paytdagi narx saqlanadi, shunda mahsulot narxi keyinroq o'zgarsa ham eski buyurtmalar to'g'ri ko'rsatiladi.
- **Qoldiq (stock) boshqaruvi:** buyurtma tasdiqlanganda `stock_quantity` kamayadi; buyurtma bekor qilinganda (`cancelled`) avtomat qaytariladi.
- **Reyting hisoblash:** yangi sharh qo'shilganda `products.rating_avg` va `reviews_count` trigger yoki background job orqali qayta hisoblanadi.
- **Buyurtma holati state machine:** `pending → processing → shipped → delivered`, istalgan bosqichda `cancelled`ga o'tishi mumkin; har bir o'tish loglanadi (audit uchun `order_status_history` jadvali qo'shilishi mumkin).
- **Savat birlashtirish:** mehmon sifatida yig'ilgan savat, login qilingach foydalanuvchi savatiga ko'chiriladi (mavjud mahsulotlar miqdori qo'shiladi).

### Xavfsizlik

- Parollar **bcrypt/argon2** bilan xeshlanadi; OTP kodlar faqat bir martalik va muddati cheklangan.
- **JWT access + refresh token** sxemasi; access token qisqa muddatli (15-30 daqiqa), refresh token uzoq muddatli va `httpOnly` cookie'da saqlanadi.
- Login va OTP endpointlarida **rate limiting** (masalan, IP/telefon bo'yicha daqiqasiga 5 urinish) qo'llanadi — bruteforce hujumlarining oldini olish uchun.
- To'lov webhooklarida provayderdan kelgan **imzo (signature)** majburiy tekshiriladi, aks holda soxta "to'landi" so'rovlari qabul qilinmaydi.
- Barcha kiruvchi ma'lumotlar (input validation) DTO/schema orqali tekshiriladi, SQL so'rovlar faqat ORM yoki parametrlangan so'rovlar bilan yoziladi (SQL injection oldini olish).
- Butun sayt **HTTPS** ostida ishlaydi.

### Keshlash va tezlik (Performance)

- **Redis** orqali: kategoriya daraxti, bosh sahifa bannerlari, eng ko'p sotilgan mahsulotlar keshlanadi (TTL bilan, masalan 5-10 daqiqa).
- Qidiruv autokomplit natijalari ham Redis yoki Elasticsearch orqali millisekundlarda qaytariladi.
- Mahsulot rasmlari CDN orqali tarqatiladi, turli o'lchamdagi (thumbnail, katta rasm) versiyalar oldindan generatsiya qilinadi.
- Katalog/filtr so'rovlari uchun `category_id`, `price`, `brand_id` ustunlariga **indeks** qo'yiladi, chunki bu eng ko'p filtrlanadigan maydonlar.

---

## Keyingi qadam sifatida taklif

Agar kerak bo'lsa, men quyidagilarni ham tayyorlab berishim mumkin:

- Yuqoridagi jadvallar asosida tayyor **PostgreSQL migration (SQL) fayllari**.
- Barcha endpointlar uchun **OpenAPI/Swagger** spetsifikatsiyasi.
- To'liq **ER-diagramma** (jadvallar orasidagi bog'lanishlarni vizual ko'rsatadigan).

Qaysi birini xohlasangiz, ayting — shu yo'nalishda davom etamiz.
