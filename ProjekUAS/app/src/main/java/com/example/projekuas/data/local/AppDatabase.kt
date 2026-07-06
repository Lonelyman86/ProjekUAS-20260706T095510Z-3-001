package com.example.projekuas.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [Vocabulary::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun vocabularyDao(): VocabularyDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "dokugaku_db"
                )
                .addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        INSTANCE?.let { database ->
                            CoroutineScope(Dispatchers.IO).launch {
                                populateDatabase(database.vocabularyDao())
                            }
                        }
                    }
                })
                .build()
                INSTANCE = instance
                instance
            }
        }

        suspend fun populateDatabase(dao: VocabularyDao) {
            val list = mutableListOf<Vocabulary>()
            
            // --- Pengolahan Makanan (100) ---
            val foodProcessing = listOf(
                Triple("加熱", "kanetsu", "Pemanasan"), Triple("冷却", "reikyaku", "Pendinginan"),
                Triple("解凍", "kaitou", "Pencairan (Thawing)"), Triple("洗浄", "senjou", "Pencucian"),
                Triple("殺菌", "sakkin", "Sterilisasi/Pembunuhan Bakteri"), Triple("包装", "housou", "Pengemasan"),
                Triple("検品", "kenpin", "Inspeksi Barang"), Triple("出荷", "shukka", "Pengiriman"),
                Triple("温度管理", "ondokanri", "Manajemen Suhu"), Triple("品質管理", "hinshitsukanri", "Kontrol Kualitas"),
                Triple("異物混入", "ibutsu konnyuu", "Kontaminasi Benda Asing"), Triple("衛生", "eisei", "Higienis/Sanitasi"),
                Triple("手袋", "tebukuro", "Sarung Tangan"), Triple("帽子", "boushi", "Topi"),
                Triple("白衣", "hakui", "Jas Putih/Seragam"), Triple("消毒", "shoudoku", "Desinfeksi"),
                Triple("まな板", "manaita", "Talenan"), Triple("包丁", "houchou", "Pisau"),
                Triple("計量", "keiryou", "Penimbangan"), Triple("混ぜる", "mazeru", "Mencampur"),
                Triple("切る", "kiru", "Memotong"), Triple("焼く", "yaku", "Memanggang"),
                Triple("蒸す", "musu", "Mengukus"), Triple("揚げる", "ageru", "Menggoreng"),
                Triple("茹でる", "yuderu", "Merebus"), Triple("皮むき", "kawamuki", "Pengupasan Kulit"),
                Triple("鮮度", "sendo", "Kesegaran"), Triple("賞味期限", "shoumikigen", "Tanggal Kadaluarsa (Rasa)"),
                Triple("消費期限", "shouhikigen", "Batas Konsumsi"), Triple("原材料", "genzairyou", "Bahan Baku"),
                Triple("添加物", "tenkabutsu", "Bahan Tambahan"), Triple("アレルギー", "arerugii", "Alergi"),
                Triple("清掃", "seisou", "Pembersihan"), Triple("整理", "seiri", "Ringkas (5S)"),
                Triple("整頓", "seiton", "Rapi (5S)"), Triple("清掃", "seisou", "Resik (5S)"),
                Triple("清潔", "seiketsu", "Rawat (5S)"), Triple("しつけ", "shitsuke", "Rajin (5S)"),
                Triple("異臭", "ishuu", "Bau Aneh"), Triple("変色", "henshoku", "Perubahan Warna"),
                Triple("乾燥", "kansou", "Pengeringan"), Triple("粉末", "funmatsu", "Bubuk"),
                Triple("液体", "ekitai", "Cairan"), Triple("固体", "kotai", "Padat"),
                Triple("容器", "youki", "Wadah"), Triple("段ボール", "danbooru", "Kardus"),
                Triple("ラベル", "raberu", "Label"), Triple("機械", "kikai", "Mesin"),
                Triple("故障", "koshou", "Kerusakan Mesin"), Triple("点検", "tenken", "Pengecekan"),
                Triple("潤滑油", "junkatsuyu", "Pelumas"), Triple("防虫", "bouchuu", "Anti Serangga"),
                Triple("鼠族", "sozoku", "Tikus (Hama)"), Triple("排水", "haisui", "Saluran Pembuangan"),
                Triple("廃棄", "haiki", "Pembuangan Limbah"), Triple("換気", "kanki", "Ventilasi"),
                Triple("湿度", "shitsudo", "Kelembaban"), Triple("加工", "kakou", "Pengolahan"),
                Triple("原料", "genryou", "Bahan Dasar"), Triple("製品", "seihin", "Produk Jadi"),
                Triple("半製品", "hanseihin", "Produk Setengah Jadi"), Triple("在庫", "zaiko", "Stok"),
                Triple("納品", "nouhin", "Penerimaan Barang"), Triple("伝票", "denpyou", "Slip/Nota"),
                Triple("台車", "daisha", "Troli"), Triple("コンテナ", "kontena", "Kontainer"),
                Triple("冷蔵庫", "reizouko", "Kulkas"), Triple("冷凍庫", "reitoukoko", "Freezer"),
                Triple("作業着", "sagyougi", "Pakaian Kerja"), Triple("長靴", "nagagutsu", "Sepatu Boot"),
                Triple("マスク", "masuku", "Masker"), Triple("粘着ローラー", "nenchaku rooraa", "Sticky Roller"),
                Triple("エアシャワー", "ea shawaa", "Air Shower"), Triple("手洗い", "tearai", "Cuci Tangan"),
                Triple("爪", "tsume", "Kuku"), Triple("怪我", "kega", "Luka"),
                Triple("体調不良", "taichou furyou", "Kondisi Tubuh Buruk"), Triple("報告", "houkoku", "Lapor (Hourensou)"),
                Triple("連絡", "renraku", "Hubungi (Hourensou)"), Triple("相談", "soudan", "Konsultasi (Hourensou)"),
                Triple("手順書", "tejunsho", "SOP/Buku Panduan"), Triple("効率", "kouritsu", "Efisiensi"),
                Triple("歩留まり", "budomari", "Yield/Hasil Produksi"), Triple("不合格", "fugoukaku", "Tidak Lulus QC"),
                Triple("良品", "ryouhin", "Produk Bagus"), Triple("欠陥", "kekkan", "Cacat"),
                Triple("摩耗", "mamou", "Keausan"), Triple("腐敗", "fuhai", "Pembusukan"),
                Triple("発酵", "hakkou", "Fermentasi"), Triple("熟成", "jukusei", "Pematangan"),
                Triple("調味料", "choumiryou", "Bumbu"), Triple("配合", "haigou", "Formulasi/Campuran"),
                Triple("撹拌", "kakuhan", "Pengadukan"), Triple("充填", "juuten", "Pengisian"),
                Triple("密封", "mippuu", "Penyegelan Rapat"), Triple("真空", "shinkuu", "Vakum"),
                Triple("重量", "juuryou", "Berat"), Triple("容量", "youryou", "Kapasitas"),
                Triple("規格", "kikaku", "Standar/Spesifikasi"), Triple("記録", "kiroku", "Catatan/Rekam")
            )
            foodProcessing.forEach { list.add(Vocabulary(kanji_word = it.first, romaji_word = it.second, meaning = it.third, category = "Pengolahan Makanan")) }

            // --- Restoran (100) ---
            val restaurant = listOf(
                Triple("接客", "sekkyaku", "Pelayanan Pelanggan"), Triple("いらっしゃいませ", "irasshaimase", "Selamat Datang"),
                Triple("注文", "chuumon", "Pesanan"), Triple("お会計", "okaikei", "Pembayaran"),
                Triple("予約", "yoyaku", "Reservasi"), Triple("満席", "manseki", "Kursi Penuh"),
                Triple("空席", "kuuseki", "Kursi Kosong"), Triple("案内", "annai", "Pemandu/Mengarahkan"),
                Triple("お冷", "ohiya", "Air Dingin"), Triple("お茶", "ocha", "Teh"),
                Triple("メニュー", "menyuu", "Menu"), Triple("本日のおすすめ", "honjitsu no osusume", "Rekomendasi Hari Ini"),
                Triple("定食", "teishoku", "Paket Makanan"), Triple("単品", "tanpin", "Menu Satuan"),
                Triple("飲み放題", "nomihoudai", "All You Can Drink"), Triple("食べ放題", "tabehoudai", "All You Can Eat"),
                Triple("禁煙席", "kin-enseki", "Area Bebas Rokok"), Triple("喫煙席", "kitsuenseki", "Area Merokok"),
                Triple("取り皿", "torizara", "Piring Kecil"), Triple("お箸", "ohashi", "Sumpit"),
                Triple("スプーン", "supuun", "Sendok"), Triple("フォーク", "fooku", "Garpu"),
                Triple("ナイフ", "naifu", "Pisau Makan"), Triple("お手洗い", "otearai", "Toilet"),
                Triple("伝票", "denpyou", "Bon/Nota"), Triple("レジ", "reji", "Kasir"),
                Triple("お釣り", "otsuri", "Uang Kembalian"), Triple("領収書", "ryoushuusho", "Kwitansi"),
                Triple("持ち帰り", "mochikaeri", "Take Away"), Triple("店内", "tennai", "Dine In"),
                Triple("ラストオーダー", "rasuto oodaa", "Pesanan Terakhir"), Triple("営業中", "eigyouchuu", "Sedang Buka"),
                Triple("準備中", "junbichuu", "Sedang Persiapan"), Triple("定休日", "teikyuubi", "Hari Libur Rutin"),
                Triple("厨房", "chuubou", "Dapur"), Triple("ホール", "hooru", "Area Depan (Hall)"),
                Triple("洗い場", "araiba", "Tempat Cuci Piring"), Triple("食器", "shokki", "Peralatan Makan"),
                Triple("グラス", "gurasu", "Gelas"), Triple("お盆", "obon", "Nampan"),
                Triple("前菜", "zensai", "Makanan Pembuka"), Triple("主食", "shushoku", "Makanan Pokok"),
                Triple("デザート", "dezaato", "Makanan Penutup"), Triple("飲み物", "nomimono", "Minuman"),
                Triple("お酒", "osake", "Sake/Alkohol"), Triple("生ビール", "namabiiru", "Bir Draft"),
                Triple("日本酒", "nihonshu", "Sake Jepang"), Triple("焼酎", "shouchuu", "Shochu"),
                Triple("ワイン", "wain", "Anggur"), Triple("炭酸水", "tansansui", "Air Soda"),
                Triple("氷", "koori", "Es Batu"), Triple("砂糖", "satou", "Gula"),
                Triple("塩", "shio", "Garam"), Triple("醤油", "shouyu", "Kecap Asin"),
                Triple("味噌", "miso", "Miso"), Triple("酢", "su", "Cuka"),
                Triple("油", "abura", "Minyak"), Triple("激辛", "gekikara", "Sangat Pedas"),
                Triple("薄味", "usuaji", "Rasa Hambar"), Triple("濃い味", "koiaji", "Rasa Kuat/Asin"),
                Triple("アレルギー", "arerugii", "Alergi"), Triple("苦手なもの", "nigate na mono", "Yang Tidak Disukai"),
                Triple("大盛り", "oomori", "Porsi Besar"), Triple("少なめ", "sukuname", "Porsi Sedikit"),
                Triple("おかわり", "okawari", "Tambah Lagi"), Triple("セルフサービス", "serufu saabisu", "Self Service"),
                Triple("呼び出しベル", "yobidashi beru", "Bel Pemanggil"), Triple("領収書", "ryoushuusho", "Kwitansi"),
                Triple("クレジットカード", "kurejitto kaado", "Kartu Kredit"), Triple("現金", "genkin", "Tunai"),
                Triple("電子マネー", "denshi manee", "Uang Elektronik"), Triple("領収証", "ryoushuushou", "Tanda Terima"),
                Triple("お名前", "onamae", "Nama"), Triple("人数", "ninzuu", "Jumlah Orang"),
                Triple("子供用椅子", "kodomoyou isu", "Kursi Anak"), Triple("禁煙", "kin-en", "Dilarang Merokok"),
                Triple("喫煙", "kitsuen", "Merokok"), Triple("清掃", "seisou", "Pembersihan"),
                Triple("消毒", "shoudoku", "Desinfeksi"), Triple("笑顔", "egao", "Senyuman"),
                Triple("挨拶", "aisatsu", "Salam"), Triple("身だしなみ", "midashinami", "Penampilan Diri"),
                Triple("制服", "seifuku", "Seragam"), Triple("エプロン", "epuron", "Celemek"),
                Triple("名札", "nafuda", "Tag Nama"), Triple("賄い", "makanai", "Makan Karyawan"),
                Triple("シフト", "shifuto", "Shift Kerja"), Triple("時給", "jikyuu", "Upah Per Jam"),
                Triple("交通費", "koutsuuhi", "Biaya Transportasi"), Triple("まかない", "makanai", "Makan Karyawan"),
                Triple("まごころ", "magokoro", "Ketulusan Hati"), Triple("おもてなし", "omotenashi", "Keramah-tamahan"),
                Triple("提供", "teikyou", "Penyajian"), Triple("片付け", "katazuke", "Membereskan"),
                Triple("残飯", "zanpan", "Sisa Makanan"), Triple("ゴミ箱", "gomibako", "Tempat Sampah"),
                Triple("換気", "kanki", "Ventilasi"), Triple("照明", "shoumei", "Pencahayaan"),
                Triple("冷房", "reibou", "AC (Pendingin)"), Triple("暖房", "danbou", "Penghangat")
            )
            restaurant.forEach { list.add(Vocabulary(kanji_word = it.first, romaji_word = it.second, meaning = it.third, category = "Restoran")) }

            // --- Bahasa Jepang Dasar (100) ---
            val basicJapanese = listOf(
                Triple("私", "watashi", "Saya"), Triple("あなた", "anata", "Anda"),
                Triple("人", "hito", "Orang"), Triple("子供", "kodomo", "Anak-anak"),
                Triple("大人", "otona", "Dewasa"), Triple("家族", "kazoku", "Keluarga"),
                Triple("父", "chichi", "Ayah"), Triple("母", "haha", "Ibu"),
                Triple("兄", "ani", "Kakak Laki-laki"), Triple("姉", "ane", "Kakak Perempuan"),
                Triple("弟", "otouto", "Adik Laki-laki"), Triple("妹", "imouto", "Adik Perempuan"),
                Triple("友だち", "tomodachi", "Teman"), Triple("先生", "sensei", "Guru"),
                Triple("学生", "gakusei", "Siswa"), Triple("会社員", "kaishain", "Karyawan"),
                Triple("日本人", "nihonjin", "Orang Jepang"), Triple("日本語", "nihongo", "Bahasa Jepang"),
                Triple("学校", "gakkou", "Sekolah"), Triple("病院", "byouin", "Rumah Sakit"),
                Triple("銀行", "ginkou", "Bank"), Triple("交番", "kouban", "Pos Polisi"),
                Triple("店", "mise", "Toko"), Triple("駅", "eki", "Stasiun"),
                Triple("家", "ie", "Rumah"), Triple("部屋", "heya", "Kamar"),
                Triple("机", "tsukue", "Meja"), Triple("椅子", "isu", "Kursi"),
                Triple("本", "hon", "Buku"), Triple("ノート", "nooto", "Catatan"),
                Triple("ペン", "pen", "Pena"), Triple("電話", "denwa", "Telepon"),
                Triple("時計", "tokei", "Jam"), Triple("傘", "kasa", "Payung"),
                Triple("鞄", "kaban", "Tas"), Triple("靴", "kutsu", "Sepatu"),
                Triple("服", "fuku", "Pakaian"), Triple("食べ物", "tabemono", "Makanan"),
                Triple("飲み物", "nomimono", "Minuman"), Triple("朝ごはん", "asagohan", "Sarapan"),
                Triple("昼ごはん", "hirugohan", "Makan Siang"), Triple("晩ごはん", "bangohan", "Makan Malam"),
                Triple("水", "mizu", "Air"), Triple("肉", "niku", "Daging"),
                Triple("魚", "sakana", "Ikan"), Triple("野菜", "yasai", "Sayuran"),
                Triple("果物", "kudamono", "Buah-buahan"), Triple("卵", "tamago", "Telur"),
                Triple("パン", "pan", "Roti"), Triple("米", "kome", "Beras"),
                Triple("今日", "kyou", "Hari Ini"), Triple("明日", "ashita", "Besok"),
                Triple("昨日", "kinou", "Kemarin"), Triple("今", "ima", "Sekarang"),
                Triple("朝", "asa", "Pagi"), Triple("昼", "hiru", "Siang"),
                Triple("夜", "yoru", "Malam"), Triple("毎日", "mainichi", "Setiap Hari"),
                Triple("月曜日", "getsuyoubi", "Senin"), Triple("火曜日", "kayoubi", "Selasa"),
                Triple("水曜日", "suiyoubi", "Rabu"), Triple("木曜日", "mokuyoubi", "Kamis"),
                Triple("金曜日", "kin-youbi", "Jumat"), Triple("土曜日", "doyoubi", "Sabtu"),
                Triple("日曜日", "nichiyoubi", "Minggu"), Triple("１月", "ichigatsu", "Januari"),
                Triple("時間", "jikan", "Waktu"), Triple("分", "fun/pun", "Menit"),
                Triple("一", "ichi", "Satu"), Triple("二", "ni", "Dua"),
                Triple("三", "san", "Tiga"), Triple("四", "yon/shi", "Empat"),
                Triple("五", "go", "Lima"), Triple("六", "roku", "Enam"),
                Triple("七", "nana/shichi", "Tujuh"), Triple("八", "hachi", "Delapan"),
                Triple("九", "kyuu", "Sembilan"), Triple("十", "juu", "Sepuluh"),
                Triple("百", "hyaku", "Seratus"), Triple("千", "sen", "Seribu"),
                Triple("万", "man", "Sepuluh Ribu"), Triple("円", "en", "Yen"),
                Triple("行く", "iku", "Pergi"), Triple("来る", "kuru", "Datang"),
                Triple("食べる", "taberu", "Makan"), Triple("飲む", "nomu", "Minum"),
                Triple("見る", "miru", "Melihat"), Triple("聞く", "kiku", "Mendengar"),
                Triple("読む", "yomu", "Membaca"), Triple("書く", "kaku", "Menulis"),
                Triple("話す", "hanasu", "Berbicara"), Triple("寝る", "neru", "Tidur"),
                Triple("起きる", "okiru", "Bangun"), Triple("大きい", "ookii", "Besar"),
                Triple("小さい", "chiisai", "Kecil"), Triple("いい", "ii", "Bagus/Baik"),
                Triple("悪い", "warui", "Buruk"), Triple("高い", "takai", "Tinggi/Mahal"),
                Triple("安い", "yasui", "Murah"), Triple("おいしい", "oishii", "Enak"),
                Triple("熱い", "atsui", "Panas"), Triple("冷たい", "tsumetai", "Dingin (Benda)")
            )
            basicJapanese.forEach { list.add(Vocabulary(kanji_word = it.first, romaji_word = it.second, meaning = it.third, category = "Umum")) }

            // Batch insert for better performance
            list.forEach { dao.insert(it) }
        }
    }
}
