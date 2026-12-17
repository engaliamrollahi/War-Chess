package com.example.chess

object MilitaryArsenalCatalog {

    val allUnits: List<MilitaryUnitSpec> = listOf(
        // ================= DEFAULT =================
        MilitaryUnitSpec("def_inf_pawn", "پیاده‌نظام M4A1", "تفنگ تهاجمی خط مقدم", UnitCategory.INFANTRY, ArmyMode.DEFAULT, suggestedRole = PieceType.PAWN),
        MilitaryUnitSpec("def_inf_knight", "تک‌تیرانداز Barrett", "تیرانداز دوربرد", UnitCategory.INFANTRY, ArmyMode.DEFAULT, suggestedRole = PieceType.KNIGHT),
        MilitaryUnitSpec("def_inf_bishop", "اپراتور لیزر", "هدایت پهپاد تاکتیکی", UnitCategory.INFANTRY, ArmyMode.DEFAULT, suggestedRole = PieceType.BISHOP),
        MilitaryUnitSpec("def_inf_rook", "ضدزره RPG-29", "نیروی سنگین خطی", UnitCategory.INFANTRY, ArmyMode.DEFAULT, suggestedRole = PieceType.ROOK),
        MilitaryUnitSpec("def_inf_queen", "کماندوی سایبری", "دو قبضه MP7 + زره پلاسما", UnitCategory.INFANTRY, ArmyMode.DEFAULT, suggestedRole = PieceType.QUEEN),
        MilitaryUnitSpec("def_inf_king", "فرمانده کل", "ستاد فرماندهی میدان", UnitCategory.INFANTRY, ArmyMode.DEFAULT, suggestedRole = PieceType.KING),

        MilitaryUnitSpec("def_arm_mbt", "تانک مدرن M1A2", "زره واکنشی و توپ ۱۲۰ میلی‌متری", UnitCategory.ARMORED, ArmyMode.DEFAULT, suggestedRole = PieceType.ROOK),
        MilitaryUnitSpec("def_arm_ifv", "نفربر زرهی Stryker", "خودروی پیاده‌نظام مکانیزه", UnitCategory.ARMORED, ArmyMode.DEFAULT, suggestedRole = PieceType.PAWN),
        MilitaryUnitSpec("def_arm_cmd", "تانک فرماندهی سنگین", "ستاد زرهی متحرک", UnitCategory.ARMORED, ArmyMode.DEFAULT, suggestedRole = PieceType.KING),

        MilitaryUnitSpec("def_heli_ah", "بالگرد تهاجمی AH-64", "موشک ضدتانک هلفایر", UnitCategory.HELICOPTER, ArmyMode.DEFAULT, suggestedRole = PieceType.QUEEN),
        MilitaryUnitSpec("def_heli_scout", "بالگرد شناسایی مسلح", "راکت‌انداز هوایی سریع", UnitCategory.HELICOPTER, ArmyMode.DEFAULT, suggestedRole = PieceType.KNIGHT),

        MilitaryUnitSpec("def_air_jet", "جنگنده نسل ۵ پنهان‌کار", "برتری هوایی و موشک فراصوت", UnitCategory.AIRCRAFT, ArmyMode.DEFAULT, suggestedRole = PieceType.QUEEN),
        MilitaryUnitSpec("def_air_strike", "جنگنده پشتیبانی نزدیک", "حمله دقیق به اهداف زمینی", UnitCategory.AIRCRAFT, ArmyMode.DEFAULT, suggestedRole = PieceType.BISHOP),

        MilitaryUnitSpec("def_ship_dest", "ناوشکن موشک‌انداز", "رادار فازی و موشک کروز", UnitCategory.SHIP, ArmyMode.DEFAULT, suggestedRole = PieceType.ROOK),
        MilitaryUnitSpec("def_ship_cv", "ناو فرماندهی دریایی", "ناوگان اصلی نبرد اقیانوسی", UnitCategory.SHIP, ArmyMode.DEFAULT, suggestedRole = PieceType.KING),

        // ================= BY COUNTRY: IRAN =================
        MilitaryUnitSpec("ir_inf", "تکاور صابرین / فاتح", "یگان ویژه پیاده با سلاح مصاف", UnitCategory.INFANTRY, ArmyMode.BY_COUNTRY, country = ArmyCountry.IRAN),
        MilitaryUnitSpec("ir_arm_karrar", "تانک پیشرفته کرار", "زره کامپوزیت و سامانه کنترل آتش", UnitCategory.ARMORED, ArmyMode.BY_COUNTRY, country = ArmyCountry.IRAN),
        MilitaryUnitSpec("ir_arm_zulfiqar", "تانک ذوالفقار ۳", "خودروی زرهی بومی", UnitCategory.ARMORED, ArmyMode.BY_COUNTRY, country = ArmyCountry.IRAN),
        MilitaryUnitSpec("ir_heli_toufan", "بالگرد تهاجمی طوفان ۲", "مجهز به موشک ضدزره قاصد", UnitCategory.HELICOPTER, ArmyMode.BY_COUNTRY, country = ArmyCountry.IRAN),
        MilitaryUnitSpec("ir_air_f14", "جنگنده F-14 تامکت", "رهگیر دوربرد نیروی هوایی", UnitCategory.AIRCRAFT, ArmyMode.BY_COUNTRY, country = ArmyCountry.IRAN),
        MilitaryUnitSpec("ir_air_kowsar", "جنگنده بومی کوثر", "جنگنده تاکتیکی چابک", UnitCategory.AIRCRAFT, ArmyMode.BY_COUNTRY, country = ArmyCountry.IRAN),
        MilitaryUnitSpec("ir_ship_jamaran", "ناوشکن جماران / دنا", "مجهز به موشک‌های کروز دریایی", UnitCategory.SHIP, ArmyMode.BY_COUNTRY, country = ArmyCountry.IRAN),

        // ================= BY COUNTRY: RUSSIA =================
        MilitaryUnitSpec("ru_inf", "تکاور اسپتسناز (AK-12)", "نیروی ویژه پیاده روسیه", UnitCategory.INFANTRY, ArmyMode.BY_COUNTRY, country = ArmyCountry.RUSSIA),
        MilitaryUnitSpec("ru_arm_t90", "تانک T-90M پروریف", "زره کانتاکت و توپ ۱۲۵ میلی‌متری", UnitCategory.ARMORED, ArmyMode.BY_COUNTRY, country = ArmyCountry.RUSSIA),
        MilitaryUnitSpec("ru_arm_armata", "تانک T-14 آرماتا", "برجک بدون سرنشین و دفاع فعال", UnitCategory.ARMORED, ArmyMode.BY_COUNTRY, country = ArmyCountry.RUSSIA),
        MilitaryUnitSpec("ru_heli_ka52", "بالگرد کاموف Ka-52", "ملخ هم‌محور و موشک ویخر", UnitCategory.HELICOPTER, ArmyMode.BY_COUNTRY, country = ArmyCountry.RUSSIA),
        MilitaryUnitSpec("ru_air_su57", "جنگنده پنهان‌کار Su-57", "جنگنده نسل پنجم روسیه", UnitCategory.AIRCRAFT, ArmyMode.BY_COUNTRY, country = ArmyCountry.RUSSIA),
        MilitaryUnitSpec("ru_ship_kuz", "رزم‌ناو پطر کبیر", "ناو اتمی موشک‌انداز", UnitCategory.SHIP, ArmyMode.BY_COUNTRY, country = ArmyCountry.RUSSIA),

        // ================= BY COUNTRY: USA =================
        MilitaryUnitSpec("us_inf", "رنجرز و تفنگداران (XM7)", "پیاده‌نظام پیشرفته آمریکا", UnitCategory.INFANTRY, ArmyMode.BY_COUNTRY, country = ArmyCountry.USA),
        MilitaryUnitSpec("us_arm_abrams", "تانک M1A2 آبرامز", "موتور توربین گازی و زره چابهام", UnitCategory.ARMORED, ArmyMode.BY_COUNTRY, country = ArmyCountry.USA),
        MilitaryUnitSpec("us_arm_bradley", "نفربر M2 بردلی", "موشک ضدتانک تاو و توپ ۲۵ م‌م", UnitCategory.ARMORED, ArmyMode.BY_COUNTRY, country = ArmyCountry.USA),
        MilitaryUnitSpec("us_heli_apache", "بالگرد AH-64E آپاچی", "رادار لانگبو و موشک هلفایر", UnitCategory.HELICOPTER, ArmyMode.BY_COUNTRY, country = ArmyCountry.USA),
        MilitaryUnitSpec("us_air_f22", "جنگنده F-22 رپتور", "جنگنده برتری هوایی رادارگریز", UnitCategory.AIRCRAFT, ArmyMode.BY_COUNTRY, country = ArmyCountry.USA),
        MilitaryUnitSpec("us_ship_burke", "ناوشکن آرلی برک", "سامانه دفاع موشکی ایجیس", UnitCategory.SHIP, ArmyMode.BY_COUNTRY, country = ArmyCountry.USA),

        // ================= BY COUNTRY: CHINA =================
        MilitaryUnitSpec("cn_inf", "پیاده‌نظام مکانیزه (QBZ-191)", "یگان واکنش سریع ارتش چین", UnitCategory.INFANTRY, ArmyMode.BY_COUNTRY, country = ArmyCountry.CHINA),
        MilitaryUnitSpec("cn_arm_type99", "تانک سنگین Type-99A", "لیزر اخلال‌گر و زره ماژولار", UnitCategory.ARMORED, ArmyMode.BY_COUNTRY, country = ArmyCountry.CHINA),
        MilitaryUnitSpec("cn_heli_z10", "بالگرد تهاجمی Z-10", "بالگرد ضدزره نیروی زمینی چین", UnitCategory.HELICOPTER, ArmyMode.BY_COUNTRY, country = ArmyCountry.CHINA),
        MilitaryUnitSpec("cn_air_j20", "جنگنده رادارگریز J-20", "اژدهای قدرتمند نسل پنجم", UnitCategory.AIRCRAFT, ArmyMode.BY_COUNTRY, country = ArmyCountry.CHINA),
        MilitaryUnitSpec("cn_ship_type055", "ناوشکن سنگین Type-055", "۱۱۲ پرتابگر عمودی موشک", UnitCategory.SHIP, ArmyMode.BY_COUNTRY, country = ArmyCountry.CHINA),

        // ================= BY WAR: WWI =================
        MilitaryUnitSpec("ww1_de_inf", "طوفان‌سوار آلمان (MP-18)", "پیاده تهاجمی جنگ جهانی اول", UnitCategory.INFANTRY, ArmyMode.BY_WAR, war = HistoricalWar.WWI, warFaction = WarFaction.GERMANY),
        MilitaryUnitSpec("ww1_de_arm", "تانک سنگین A7V", "نخستین زره‌پوش جنگی آلمان", UnitCategory.ARMORED, ArmyMode.BY_WAR, war = HistoricalWar.WWI, warFaction = WarFaction.GERMANY),
        MilitaryUnitSpec("ww1_de_air", "جنگنده سه باله Fokker Dr.I", "پرواز بارون سرخ بر فراز سنگرها", UnitCategory.AIRCRAFT, ArmyMode.BY_WAR, war = HistoricalWar.WWI, warFaction = WarFaction.GERMANY),
        MilitaryUnitSpec("ww1_de_ship", "نبردناو SMS Bayern", "ناوگان دریایی امپراتوری آلمان", UnitCategory.SHIP, ArmyMode.BY_WAR, war = HistoricalWar.WWI, warFaction = WarFaction.GERMANY),

        MilitaryUnitSpec("ww1_uk_inf", "پیاده‌نظام تامی (Lee-Enfield)", "تیراندازان سنگر بریتانیا", UnitCategory.INFANTRY, ArmyMode.BY_WAR, war = HistoricalWar.WWI, warFaction = WarFaction.BRITAIN),
        MilitaryUnitSpec("ww1_uk_arm", "تانک Mark IV بریتانیا", "پیشگام عبور از سیم‌خاردار و سنگر", UnitCategory.ARMORED, ArmyMode.BY_WAR, war = HistoricalWar.WWI, warFaction = WarFaction.BRITAIN),
        MilitaryUnitSpec("ww1_uk_air", "هواپیمای Sopwith Camel", "دو باله چابک نیروی هوایی سلطنتی", UnitCategory.AIRCRAFT, ArmyMode.BY_WAR, war = HistoricalWar.WWI, warFaction = WarFaction.BRITAIN),
        MilitaryUnitSpec("ww1_uk_ship", "نبردناو HMS Dreadnought", "تحول‌بخش نیروی دریایی جهان", UnitCategory.SHIP, ArmyMode.BY_WAR, war = HistoricalWar.WWI, warFaction = WarFaction.BRITAIN),

        MilitaryUnitSpec("ww1_fr_inf", "سرباز پوالو فرانسه", "مدافعان نبرد وردن", UnitCategory.INFANTRY, ArmyMode.BY_WAR, war = HistoricalWar.WWI, warFaction = WarFaction.FRANCE),
        MilitaryUnitSpec("ww1_fr_arm", "تانک رنو FT-17", "نخستین تانک با برجک چرخان", UnitCategory.ARMORED, ArmyMode.BY_WAR, war = HistoricalWar.WWI, warFaction = WarFaction.FRANCE),
        MilitaryUnitSpec("ww1_fr_air", "جنگنده SPAD S.XIII", "شکارچی دو باله فرانسوی", UnitCategory.AIRCRAFT, ArmyMode.BY_WAR, war = HistoricalWar.WWI, warFaction = WarFaction.FRANCE),
        MilitaryUnitSpec("ww1_fr_ship", "نبردناو Bretagne", "ناوگان مدیترانه فرانسه", UnitCategory.SHIP, ArmyMode.BY_WAR, war = HistoricalWar.WWI, warFaction = WarFaction.FRANCE),

        MilitaryUnitSpec("ww1_ru_inf", "پیاده‌نظام جبهه شرق", "تیراندازان تفنگ موسین-ناگانت", UnitCategory.INFANTRY, ArmyMode.BY_WAR, war = HistoricalWar.WWI, warFaction = WarFaction.RUSSIA_EMPIRE),
        MilitaryUnitSpec("ww1_ru_arm", "خودروی زرهی آستین-پوتیلوف", "زرهی دوبرجکه جنگ جهانی اول", UnitCategory.ARMORED, ArmyMode.BY_WAR, war = HistoricalWar.WWI, warFaction = WarFaction.RUSSIA_EMPIRE),
        MilitaryUnitSpec("ww1_ru_air", "بمب‌افکن ایلیا مورومتس", "بزرگ‌ترین هواپیمای ۴ موتوره WWI", UnitCategory.AIRCRAFT, ArmyMode.BY_WAR, war = HistoricalWar.WWI, warFaction = WarFaction.RUSSIA_EMPIRE),
        MilitaryUnitSpec("ww1_ru_ship", "نبردناو سواستوپول", "ناوگان بالتیک روسیه", UnitCategory.SHIP, ArmyMode.BY_WAR, war = HistoricalWar.WWI, warFaction = WarFaction.RUSSIA_EMPIRE),

        // ================= BY WAR: WWII =================
        MilitaryUnitSpec("ww2_de_inf", "پیاده‌نظام ورماخت (StG-44)", "مجهز به نخستین تفنگ تهاجمی تاریخ", UnitCategory.INFANTRY, ArmyMode.BY_WAR, war = HistoricalWar.WWII, warFaction = WarFaction.GERMANY),
        MilitaryUnitSpec("ww2_de_arm", "تانک تایگر ۱ (Tiger I)", "توپ مرگبار ۸۸ میلی‌متری و زره سنگین", UnitCategory.ARMORED, ArmyMode.BY_WAR, war = HistoricalWar.WWII, warFaction = WarFaction.GERMANY),
        MilitaryUnitSpec("ww2_de_heli", "بالگرد Flettner Fl-282", "بالگرد شناسایی دو ملخه WWII", UnitCategory.HELICOPTER, ArmyMode.BY_WAR, war = HistoricalWar.WWII, warFaction = WarFaction.GERMANY),
        MilitaryUnitSpec("ww2_de_air", "جنگنده Bf-109 / استوکا Ju-87", "جنگنده و بمب‌افکن شیرجه‌رو آلمان", UnitCategory.AIRCRAFT, ArmyMode.BY_WAR, war = HistoricalWar.WWII, warFaction = WarFaction.GERMANY),
        MilitaryUnitSpec("ww2_de_ship", "نبردناو بیسمارک (Bismarck)", "غول آهنی دریای آتلانتیک", UnitCategory.SHIP, ArmyMode.BY_WAR, war = HistoricalWar.WWII, warFaction = WarFaction.GERMANY),

        MilitaryUnitSpec("ww2_su_inf", "پیاده ارتش سرخ (PPSh-41)", "سربازان نبرد استالینگراد", UnitCategory.INFANTRY, ArmyMode.BY_WAR, war = HistoricalWar.WWII, warFaction = WarFaction.SOVIET_UNION),
        MilitaryUnitSpec("ww2_su_arm", "تانک T-34-85 / IS-2", "ستون فقرات زرهی شوروی در کورسک", UnitCategory.ARMORED, ArmyMode.BY_WAR, war = HistoricalWar.WWII, warFaction = WarFaction.SOVIET_UNION),
        MilitaryUnitSpec("ww2_su_air", "شکارچی Il-2 اشتورموویک", "تانک پرنده ضدزره شوروی", UnitCategory.AIRCRAFT, ArmyMode.BY_WAR, war = HistoricalWar.WWII, warFaction = WarFaction.SOVIET_UNION),
        MilitaryUnitSpec("ww2_su_ship", "رزم‌ناو کیروف (Kirov)", "نگهبان آب‌های شمال شوروی", UnitCategory.SHIP, ArmyMode.BY_WAR, war = HistoricalWar.WWII, warFaction = WarFaction.SOVIET_UNION),

        MilitaryUnitSpec("ww2_us_inf", "چتربازان ۱۰۱ هوابرد (M1)", "نیروهای پیاده نرماندی", UnitCategory.INFANTRY, ArmyMode.BY_WAR, war = HistoricalWar.WWII, warFaction = WarFaction.USA_WAR),
        MilitaryUnitSpec("ww2_us_arm", "تانک M4 شرمن", "تانک متوسط همه‌کاره متفقین", UnitCategory.ARMORED, ArmyMode.BY_WAR, war = HistoricalWar.WWII, warFaction = WarFaction.USA_WAR),
        MilitaryUnitSpec("ww2_us_heli", "بالگرد Sikorsky R-4", "نخستین بالگرد تولید انبوه متفقین", UnitCategory.HELICOPTER, ArmyMode.BY_WAR, war = HistoricalWar.WWII, warFaction = WarFaction.USA_WAR),
        MilitaryUnitSpec("ww2_us_air", "جنگنده P-51 ماستنگ", "اسکورت بردبلند و برتری هوایی", UnitCategory.AIRCRAFT, ArmyMode.BY_WAR, war = HistoricalWar.WWII, warFaction = WarFaction.USA_WAR),
        MilitaryUnitSpec("ww2_us_ship", "ناو نبرد USS آیووا", "ناوگان اقیانوس آرام آمریکا", UnitCategory.SHIP, ArmyMode.BY_WAR, war = HistoricalWar.WWII, warFaction = WarFaction.USA_WAR),

        MilitaryUnitSpec("ww2_uk_inf", "کماندوی بریتانیا (Sten)", "واحد عملیات ویژه WWII", UnitCategory.INFANTRY, ArmyMode.BY_WAR, war = HistoricalWar.WWII, warFaction = WarFaction.BRITAIN),
        MilitaryUnitSpec("ww2_uk_arm", "تانک سنگین چرچیل", "زره‌پوش پشتیبانی پیاده‌نظام", UnitCategory.ARMORED, ArmyMode.BY_WAR, war = HistoricalWar.WWII, warFaction = WarFaction.BRITAIN),
        MilitaryUnitSpec("ww2_uk_air", "جنگنده افسانه‌ای اسپیت‌فایر", "قهرمان نبرد هوایی بریتانیا", UnitCategory.AIRCRAFT, ArmyMode.BY_WAR, war = HistoricalWar.WWII, warFaction = WarFaction.BRITAIN),
        MilitaryUnitSpec("ww2_uk_ship", "نبردناو King George V", "ناو سرفرماندهی نیروی دریایی", UnitCategory.SHIP, ArmyMode.BY_WAR, war = HistoricalWar.WWII, warFaction = WarFaction.BRITAIN),

        // ================= BY WAR: IRAN - IRAQ =================
        MilitaryUnitSpec("ii_ir_inf", "رزمندگان و تکاوران کلاه‌سبز", "مدافعان خط مقدم و عملیات آبی-خاکی", UnitCategory.INFANTRY, ArmyMode.BY_WAR, war = HistoricalWar.IRAN_IRAQ, warFaction = WarFaction.IRAN_WAR),
        MilitaryUnitSpec("ii_ir_arm", "تانک چیفتن و M60 پاتون", "یگان‌های زرهی نبردهای جنوب و غرب", UnitCategory.ARMORED, ArmyMode.BY_WAR, war = HistoricalWar.IRAN_IRAQ, warFaction = WarFaction.IRAN_WAR),
        MilitaryUnitSpec("ii_ir_heli", "بالگرد کبرا AH-1J هوانیروز", "شکارچی تانک با موشک تاو", UnitCategory.HELICOPTER, ArmyMode.BY_WAR, war = HistoricalWar.IRAN_IRAQ, warFaction = WarFaction.IRAN_WAR),
        MilitaryUnitSpec("ii_ir_air", "جنگنده F-14 تامکت و F-4 فانتوم", "عملیات اچ-۳ و برتری هوایی آسمان ایران", UnitCategory.AIRCRAFT, ArmyMode.BY_WAR, war = HistoricalWar.IRAN_IRAQ, warFaction = WarFaction.IRAN_WAR),
        MilitaryUnitSpec("ii_ir_ship", "ناوچه الوند و قایق تندرو", "حفاظت از خلیج فارس و تنگه هرمز", UnitCategory.SHIP, ArmyMode.BY_WAR, war = HistoricalWar.IRAN_IRAQ, warFaction = WarFaction.IRAN_WAR),

        MilitaryUnitSpec("ii_iq_inf", "پیاده‌نظام مکانیزه عراق", "تیپ‌های پیاده خط دفاعی", UnitCategory.INFANTRY, ArmyMode.BY_WAR, war = HistoricalWar.IRAN_IRAQ, warFaction = WarFaction.IRAQ_WAR),
        MilitaryUnitSpec("ii_iq_arm", "تانک T-72 / T-55", "تیپ‌های زرهی جبهه جنوب", UnitCategory.ARMORED, ArmyMode.BY_WAR, war = HistoricalWar.IRAN_IRAQ, warFaction = WarFaction.IRAQ_WAR),
        MilitaryUnitSpec("ii_iq_heli", "بالگرد میل Mi-24 هایند", "پشتیبانی سنگین هوایی", UnitCategory.HELICOPTER, ArmyMode.BY_WAR, war = HistoricalWar.IRAN_IRAQ, warFaction = WarFaction.IRAQ_WAR),
        MilitaryUnitSpec("ii_iq_air", "جنگنده میگ-۲۵ و میراژ F1", "پروازهای رهگیر و ضدکشتی", UnitCategory.AIRCRAFT, ArmyMode.BY_WAR, war = HistoricalWar.IRAN_IRAQ, warFaction = WarFaction.IRAQ_WAR),
        MilitaryUnitSpec("ii_iq_ship", "ناوچه موشک‌انداز اوسا", "شناورهای تهاجمی خورعبدالله", UnitCategory.SHIP, ArmyMode.BY_WAR, war = HistoricalWar.IRAN_IRAQ, warFaction = WarFaction.IRAQ_WAR),

        // ================= BY GAME: CALL OF DUTY =================
        MilitaryUnitSpec("cod_inf", "جوخه Task Force 141 (Ghost)", "نیروی ویژه کاپیتان پرایس و گوست", UnitCategory.INFANTRY, ArmyMode.BY_GAME, game = GameFranchise.CALL_OF_DUTY),
        MilitaryUnitSpec("cod_arm", "تانک سنگین IAV (Modern Warfare)", "زرهی تهاجمی کیل‌استریک", UnitCategory.ARMORED, ArmyMode.BY_GAME, game = GameFranchise.CALL_OF_DUTY),
        MilitaryUnitSpec("cod_heli", "بالگرد Chopper Gunner / Little Bird", "پشتیبانی هوایی مستقیم در زوم تاکتیکی", UnitCategory.HELICOPTER, ArmyMode.BY_GAME, game = GameFranchise.CALL_OF_DUTY),
        MilitaryUnitSpec("cod_air", "توپخانه پرنده AC-130 / جت VTOL", "آتش سنگین آسمانی بر مواضع دشمن", UnitCategory.AIRCRAFT, ArmyMode.BY_GAME, game = GameFranchise.CALL_OF_DUTY),
        MilitaryUnitSpec("cod_ship", "ناو جنگی عملیات Dark Water", "پلتفرم موشکی دریایی مدرن وارفر ۲", UnitCategory.SHIP, ArmyMode.BY_GAME, game = GameFranchise.CALL_OF_DUTY),

        // ================= BY GAME: BATTLEFIELD =================
        MilitaryUnitSpec("bf_inf", "جوخه یورش‌گر و مهندس BF", "متخصص تخریب زره و فتح پرچم", UnitCategory.INFANTRY, ArmyMode.BY_GAME, game = GameFranchise.BATTLEFIELD),
        MilitaryUnitSpec("bf_arm", "تانک M1A5 و زره‌پوش LAV-25", "نبردهای همه‌جانبه زمین و ساحل", UnitCategory.ARMORED, ArmyMode.BY_GAME, game = GameFranchise.BATTLEFIELD),
        MilitaryUnitSpec("bf_heli", "بالگرد AH-1Z Viper / Nightbird", "مانور سریع و راکت ضدتانک", UnitCategory.HELICOPTER, ArmyMode.BY_GAME, game = GameFranchise.BATTLEFIELD),
        MilitaryUnitSpec("bf_air", "جت عمودپرواز F-35E / Su-57 Felon", "داگ‌فایت فراصوت در ارتفاع بالا", UnitCategory.AIRCRAFT, ArmyMode.BY_GAME, game = GameFranchise.BATTLEFIELD),
        MilitaryUnitSpec("bf_ship", "ناوشکن و قایق تهاجمی Paracel", "نبرد طوفانی دریا و جزایر بتلفیلد", UnitCategory.SHIP, ArmyMode.BY_GAME, game = GameFranchise.BATTLEFIELD)
    )

    fun filterUnits(
        loadout: FactionCustomization,
        category: UnitCategory = loadout.activeCategory
    ): List<MilitaryUnitSpec> {
        return allUnits.filter { unit ->
            if (unit.category != category || unit.mode != loadout.mode) return@filter false
            when (loadout.mode) {
                ArmyMode.DEFAULT -> true
                ArmyMode.BY_COUNTRY -> unit.country == loadout.country
                ArmyMode.BY_WAR -> unit.war == loadout.war && unit.warFaction == loadout.warFaction
                ArmyMode.BY_GAME -> unit.game == loadout.game
            }
        }
    }

    fun availableCategoriesFor(loadout: FactionCustomization): List<UnitCategory> {
        return UnitCategory.entries.filter { cat ->
            filterUnits(loadout, cat).isNotEmpty()
        }
    }

    /**
     * Resolves the effective Battlefield Environment and Domain Lock rules:
     * 1) If ANY side has a SHIP equipped (or selected activeCategory == SHIP when applying to army),
     *    the environment MUST lock to SEA!
     * 2) Else if ANY side has AIRCRAFT or HELICOPTER, the battle locks to HIGH_ALTITUDE_AIR
     *    (e.g. above forest canopy, above clouds/desert/coast)!
     * 3) Else GROUND mode on Desert, Forest, or Beach (never underwater Sea).
     */
    fun resolveEnvironment(
        preferred: BattleEnvironment,
        alpha: FactionCustomization,
        omega: FactionCustomization
    ): ResolvedBattleEnvironment {
        val allRoles = PieceType.entries
        val alphaCats = allRoles.map { alpha.effectiveCategoryFor(it, allUnits) }
        val omegaCats = allRoles.map { omega.effectiveCategoryFor(it, allUnits) }
        val combined = alphaCats + omegaCats + listOf(alpha.activeCategory, omega.activeCategory)

        val hasShip = combined.any { it == UnitCategory.SHIP }
        if (hasShip) {
            return ResolvedBattleEnvironment(
                environment = BattleEnvironment.SEA,
                domainLock = DomainLockState.SEA_LOCKED,
                lockReason = "به دلیل انتخاب کشتی جنگی، زمینه بازی به‌طور خودکار روی دریا قفل شد."
            )
        }

        val hasAir = combined.any { it == UnitCategory.AIRCRAFT || it == UnitCategory.HELICOPTER }
        if (hasAir) {
            val safeLandscape = if (preferred == BattleEnvironment.SEA) BattleEnvironment.FOREST else preferred
            return ResolvedBattleEnvironment(
                environment = safeLandscape,
                domainLock = DomainLockState.HIGH_ALTITUDE_AIR,
                lockReason = "به دلیل حضور هواپیما/هلیکوپتر، نبرد در ارتفاع بالا (فراز ${safeLandscape.persianLabel}) قفل شد."
            )
        }

        val safeGround = if (preferred == BattleEnvironment.SEA) BattleEnvironment.FOREST else preferred
        return ResolvedBattleEnvironment(
            environment = safeGround,
            domainLock = DomainLockState.GROUND,
            lockReason = null
        )
    }
}
