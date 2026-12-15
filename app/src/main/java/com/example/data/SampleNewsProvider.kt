package com.example.data

import com.example.R
import com.example.data.model.BreakingAlert
import com.example.data.model.NewsArticle
import com.example.data.model.NewsCategory
import com.example.data.model.RegionalChannel
import com.example.data.model.VideoReport

object SampleNewsProvider {

    val fallbackArticles: List<NewsArticle> = listOf(
        NewsArticle(
            id = "nr_001",
            title = "Inflasi Muara Bungo Terkendali di Akhir Tahun, Harga Pangan Strategis Stabil",
            summary = "Berdasarkan data pemantauan terbaru, sinergi pengendalian pasokan pangan di Jambi bagian barat menjaga daya beli masyarakat menjelang libur panjang.",
            contentParagraphs = listOf(
                "MUARA BUNGO — Tingkat inflasi daerah di wilayah Kabupaten Muara Bungo tercatat tetap terkendali berkat langkah cepat Tim Pengendalian Inflasi Daerah (TPID) dalam menjaga distribusi komoditas pangan strategis.",
                "Berdasarkan laporan pemantauan pasar induk dan data rilis statistik daerah, komoditas seperti beras medium, cabai merah, dan minyak goreng menunjukkan pergerakan harga yang stabil sepanjang pekan ini.",
                "Langkah operasi pasar murah yang digelar di sejumlah titik kecamatan dinilai efektif meredam gejolak permintaan musiman. Pedagang dan petani lokal juga dilibatkan langsung dalam rantai pasok untuk memangkas biaya distribusi.",
                "Pemerintah daerah menargetkan stabilitas pasokan ini berlanjut hingga awal tahun depan dengan memperkuat stok cadangan pangan di gudang daerah serta memperluas kerja sama antar-kabupaten."
            ),
            category = NewsCategory.EKONOMI,
            categoryDisplay = "EKONOMI",
            author = "Budi Prasetiyo",
            publishedAt = "14 Des 2026 • 19:20 WIB",
            readTimeMinutes = 4,
            fallbackImageRes = R.drawable.img_news_economy_1797307915480,
            articleUrl = "https://nusareport.com",
            viewCount = 4820,
            isBreaking = true,
            isHeadline = true,
            regionTag = "Muara Bungo",
            pullQuote = "Stabilitas harga bukan hanya soal angka statistik, melainkan kepastian belanja harian bagi keluarga dan petani lokal.",
            dataHighlight = "TPID mencatat 84% pasokan beras lokal berhasil diserap dari sentra produksi sekitar.",
            tags = listOf("Inflasi", "Muara Bungo", "Pangan", "Ekonomi Jambi")
        ),
        NewsArticle(
            id = "nr_002",
            title = "Digitalisasi Layanan Publik dan Transparansi Anggaran Daerah Diperkuat 2026",
            summary = "Pemerintah daerah mendorong integrasi data perencanaan hingga pengawasan anggaran secara terbuka agar partisipasi publik semakin meningkat.",
            contentParagraphs = listOf(
                "JAKARTA — Transformasi tata kelola pemerintahan berbasis data kembali menjadi sorotan utama dalam evaluasi kinerja layanan publik nasional tahun ini.",
                "Sejumlah pemerintah kabupaten dan provinsi mulai membuka dasbor realisasi anggaran yang dapat dipantau langsung oleh warga, akademisi, serta jurnalis untuk memperkuat prinsip akuntabilitas.",
                "Menurut desk politik dan pemerintahan NusaReport, keterbukaan data bukan sekadar kewajiban administratif, melainkan fondasi membangun kepercayaan publik terhadap kebijakan daerah.",
                "Ke depan, integrasi satu data antar-instansi diharapkan mempercepat perizinan usaha mikro sekaligus meminimalkan potensi penyimpangan dalam proyek pengadaan barang dan jasa."
            ),
            category = NewsCategory.POLITIK,
            categoryDisplay = "POLITIK & PEMERINTAHAN",
            author = "Mulya Jaya, S.IP, M.Si",
            publishedAt = "14 Des 2026 • 17:45 WIB",
            readTimeMinutes = 5,
            fallbackImageRes = R.drawable.img_news_hero_1797307914823,
            articleUrl = "https://nusareport.com",
            viewCount = 3940,
            isBreaking = false,
            isHeadline = true,
            regionTag = "Nasional",
            pullQuote = "Keterbukaan data adalah jembatan utama antara kebijakan pemerintah dan kepercayaan masyarakat.",
            dataHighlight = "Target integrasi 100% layanan administrasi dasar di tingkat kabupaten pada semester I 2027.",
            tags = listOf("Pemerintahan", "Transparansi", "Satu Data", "Politik")
        ),
        NewsArticle(
            id = "nr_003",
            title = "Jembatan Penghubung Antar-Kecamatan Rampung, Akses Distribusi Hasil Bumi Makin Cepat",
            summary = "Pembangunan infrastruktur strategis di lintasan sungai utama memangkas waktu tempuh warga dan armada logistik hingga separuhnya.",
            contentParagraphs = listOf(
                "JAMBI — Proyek peningkatan jembatan dan jalur penghubung utama di koridor tengah Provinsi Jambi akhirnya memasuki tahap operasional penuh minggu ini.",
                "Dengan rampungnya infrastruktur tersebut, waktu tempuh distribusi komoditas pertanian dan perkebunan dari sentra produksi menuju pusat perdagangan regional terpangkas signifikan.",
                "Warga setempat menyambut positif beroperasinya jembatan berstandar modern ini karena turut meningkatkan keselamatan lalu lintas pada jam sibuk pagi dan sore hari.",
                "Dinas terkait menegaskan pemeliharaan berkala dan pembatasan tonase kendaraan akan diterapkan secara disiplin agar usia pakai konstruksi tetap optimal."
            ),
            category = NewsCategory.INFRASTRUKTUR,
            categoryDisplay = "INFRASTRUKTUR",
            author = "Tim Redaksi NusaReport",
            publishedAt = "14 Des 2026 • 15:10 WIB",
            readTimeMinutes = 3,
            fallbackImageRes = R.drawable.img_news_infra_1797307918420,
            articleUrl = "https://nusareport.com",
            viewCount = 3510,
            isBreaking = false,
            isHeadline = true,
            regionTag = "Jambi",
            dataHighlight = "Efisiensi waktu tempuh logistik meningkat hingga 45% pada jalur lintas utama.",
            tags = listOf("Infrastruktur", "Jembatan", "Logistik", "Jambi")
        ),
        NewsArticle(
            id = "nr_004",
            title = "Indeks Pembangunan Manusia Meningkat, Kampus Daerah Dorong Riset Terapan Mahasiswa",
            summary = "Kolaborasi perguruan tinggi dan pemerintah daerah memperluas akses beasiswa serta inovasi digital untuk generasi muda.",
            contentParagraphs = listOf(
                "PENDIDIKAN — Peningkatan Indeks Pembangunan Manusia (IPM) di sejumlah daerah tidak lepas dari menguatnya akses pendidikan tinggi dan pelatihan vokasi berbasis kebutuhan industri.",
                "Sejumlah kampus di Sumatera mulai mengarahkan kurikulum riset mahasiswa agar langsung menjawab persoalan lokal, mulai dari teknologi pasca-panen hingga literasi keuangan UMKM.",
                "Para pendidik menilai generasi muda saat ini membutuhkan ekosistem belajar yang memadukan teori, analisis data, dan praktik lapangan secara seimbang.",
                "Program magang terstruktur di media, instansi publik, dan koperasi digital pun diperluas agar lulusan lebih siap bersaing di tingkat nasional."
            ),
            category = NewsCategory.PENDIDIKAN,
            categoryDisplay = "PENDIDIKAN",
            author = "Redaksi Pendidikan",
            publishedAt = "14 Des 2026 • 13:30 WIB",
            readTimeMinutes = 4,
            fallbackImageRes = R.drawable.img_news_education_1797307917792,
            articleUrl = "https://nusareport.com",
            viewCount = 2890,
            regionTag = "Nasional",
            pullQuote = "Pendidikan bermutu selalu berpijak pada data kebutuhan masyarakat dan membuka ruang inovasi bagi generasi muda.",
            tags = listOf("Pendidikan", "IPM", "Mahasiswa", "Riset")
        ),
        NewsArticle(
            id = "nr_005",
            title = "Nilai Tukar Petani Menguat, Koperasi Pangan Perluas Pola Kemitraan Berkelanjutan",
            summary = "Kenaikan harga jual gabah dan komoditas hortikultura mendorong perbaikan kesejahteraan petani di sentra pangan daerah.",
            contentParagraphs = listOf(
                "PERTANIAN — Laporan terbaru menunjukkan tren positif pada Nilai Tukar Petani (NTP) di berbagai wilayah sentra produksi padi dan perkebunan rakyat.",
                "Penguatan kelembagaan koperasi tani memungkinkan petani menjual hasil panen secara kolektif dengan harga yang lebih adil dan transparan.",
                "Pendampingan agronomi serta pemanfaatan pupuk berimbang juga membantu menjaga produktivitas lahan meski menghadapi dinamika perubahan cuaca.",
                "Pengamat pertanian mengingatkan pentingnya menjaga akses pembiayaan ringan serta kepastian irigasi agar momentum kesejahteraan petani ini bersifat jangka panjang."
            ),
            category = NewsCategory.PERTANIAN,
            categoryDisplay = "PERTANIAN & PANGAN",
            author = "Desk Agraria",
            publishedAt = "14 Des 2026 • 11:05 WIB",
            readTimeMinutes = 4,
            fallbackImageRes = R.drawable.img_news_economy_1797307915480,
            articleUrl = "https://nusareport.com",
            viewCount = 2470,
            regionTag = "Jambi",
            dataHighlight = "NTP daerah tumbuh stabil berkat serapan gabah dan komoditas unggulan.",
            tags = listOf("Pertanian", "NTP", "Koperasi", "Swasembada")
        ),
        NewsArticle(
            id = "nr_006",
            title = "Evaluasi Penegakan Hukum Daerah Tekankan Transparansi Proses dan Edukasi Warga",
            summary = "Aparat penegak hukum bersama elemen masyarakat sipil memperkuat koordinasi pencegahan tindak pidana korupsi di sektor pelayanan dasar.",
            contentParagraphs = listOf(
                "HUKUM — Penguatan sistem pencegahan pelanggaran hukum di sektor publik dinilai sama pentingnya dengan langkah penindakan.",
                "Forum evaluasi lintas lembaga menyoroti pentingnya pelaporan terbuka, perlindungan saksi, serta edukasi literasi hukum sejak tingkat desa.",
                "Berbasis pada data penanganan perkara selama setahun terakhir, kasus yang menyangkut administrasi dan tata kelola menjadi fokus perbaikan sistemik.",
                "Redaksi NusaReport mencatat keterlibatan aktif media independen turut mempercepat klarifikasi publik dan mencegah beredarnya kabar tidak akurat."
            ),
            category = NewsCategory.HUKUM,
            categoryDisplay = "HUKUM & KRIMINAL",
            author = "Desk Hukum",
            publishedAt = "13 Des 2026 • 20:15 WIB",
            readTimeMinutes = 4,
            fallbackImageRes = R.drawable.img_news_hero_1797307914823,
            articleUrl = "https://nusareport.com",
            viewCount = 3120,
            regionTag = "Nasional",
            tags = listOf("Hukum", "Transparansi", "Anti Korupsi")
        ),
        NewsArticle(
            id = "nr_007",
            title = "Layanan Kesehatan Primer Diperluas dengan Rekam Medis Elektronik Terintegrasi",
            summary = "Puskesmas dan fasilitas kesehatan tingkat pertama mulai mengoptimalkan sistem antrean dan rujukan digital bagi warga.",
            contentParagraphs = listOf(
                "KESEHATAN — Percepatan layanan kesehatan primer berbasis digital memberi kemudahan nyata bagi masyarakat dalam mengakses jadwal pemeriksaan dan riwayat medis.",
                "Integrasi data pasien antar-fasilitas mengurangi waktu tunggu administratif sekaligus membantu tenaga medis mengambil keputusan lebih cepat dan akurat.",
                "Program preventif seperti skrining rutin ibu-anak serta edukasi gizi seimbang juga kembali digencarkan di posyandu dan sekolah.",
                "Masyarakat diimbau memanfaatkan aplikasi layanan kesehatan resmi serta rutin berkonsultasi dengan tenaga medis terdekat."
            ),
            category = NewsCategory.KESEHATAN,
            categoryDisplay = "KESEHATAN",
            author = "Redaksi Kesehatan",
            publishedAt = "13 Des 2026 • 16:40 WIB",
            readTimeMinutes = 3,
            fallbackImageRes = R.drawable.img_news_education_1797307917792,
            articleUrl = "https://nusareport.com",
            viewCount = 1980,
            regionTag = "Nasional",
            tags = listOf("Kesehatan", "Puskesmas", "Digitalisasi")
        ),
        NewsArticle(
            id = "nr_008",
            title = "Festival Seni dan Budaya Lokal Angkat Ekonomi Kreatif Pelaku UMKM Daerah",
            summary = "Pertunjukan tradisi, pameran kriya, dan kuliner khas menarik ribuan pengunjung serta membuka peluang pasar baru bagi pengrajin.",
            contentParagraphs = listOf(
                "BUDAYA — Rangkaian festival seni dan budaya tahunan kembali membuktikan peran strategis tradisi lokal sebagai penggerak ekonomi kreatif masyarakat.",
                "Puluhan pelaku UMKM menampilkan tenun, batik motif daerah, kerajinan tangan, serta olahan kuliner khas yang diminati wisatawan domestik.",
                "Selain menjaga kelestarian warisan leluhur, kegiatan ini menjadi ruang temu antar-seniman muda untuk berkolaborasi dalam format digital dan pertunjukan modern.",
                "Penyelenggara menargetkan agenda budaya ini masuk dalam kalender promosi pariwisata nasional tahun mendatang."
            ),
            category = NewsCategory.BUDAYA,
            categoryDisplay = "SENI & BUDAYA",
            author = "Desk Budaya",
            publishedAt = "13 Des 2026 • 10:00 WIB",
            readTimeMinutes = 3,
            fallbackImageRes = R.drawable.img_news_infra_1797307918420,
            articleUrl = "https://nusareport.com",
            viewCount = 1760,
            regionTag = "Muara Bungo",
            tags = listOf("Budaya", "UMKM", "Pariwisata", "Jambi")
        )
    )

    val videoReports: List<VideoReport> = listOf(
        VideoReport(
            id = "vid_01",
            title = "LIVE: Laporan Khusus Inflasi Daerah & Pantauan Harga Pangan Jelang Akhir Tahun",
            channel = "NusaReport Live",
            duration = "LIVE",
            publishedAt = "Sedang berlangsung",
            viewsLabel = "1,4 rb menonton",
            thumbnailRes = R.drawable.img_news_hero_1797307914823,
            description = "Liputan langsung bersama analis ekonomi dan redaksi nusareport.com membedah data stabilitas harga pangan di Jambi dan nasional.",
            videoUrl = "https://nusareport.com",
            isLive = true
        ),
        VideoReport(
            id = "vid_02",
            title = "Menyusuri Sentra Pangan Jambi: Bagaimana Koperasi Menjaga Nilai Tukar Petani",
            channel = "Ekonomi Data",
            duration = "08:42",
            publishedAt = "2 jam lalu",
            viewsLabel = "12,8 rb tayangan",
            thumbnailRes = R.drawable.img_news_economy_1797307915480,
            description = "Dokumenter singkat dari lapangan mengenai inovasi panen dan rantai pasok adil bagi petani lokal.",
            videoUrl = "https://nusareport.com"
        ),
        VideoReport(
            id = "vid_03",
            title = "Potret Jembatan Baru Penghubung Wilayah Tengah: Sebelum dan Sesudah Dibuka",
            channel = "Liputan Khusus",
            duration = "06:15",
            publishedAt = "5 jam lalu",
            viewsLabel = "9,2 rb tayangan",
            thumbnailRes = R.drawable.img_news_infra_1797307918420,
            description = "Rekaman udara memperlihatkan dampak langsung infrastruktur baru terhadap arus lalu lintas dan distribusi logistik.",
            videoUrl = "https://nusareport.com"
        ),
        VideoReport(
            id = "vid_04",
            title = "Podcast NusaReport: Generasi Muda, Riset Kampus, dan Tantangan Literasi Data",
            channel = "Podcast",
            duration = "24:10",
            publishedAt = "Kemarin",
            viewsLabel = "6,5 rb tayangan",
            thumbnailRes = R.drawable.img_news_education_1797307917792,
            description = "Bincang santai namun tajam bersama akademisi dan mahasiswa membahas pentingnya jurnalisme berbasis fakta.",
            videoUrl = "https://nusareport.com"
        )
    )

    val regionalChannels: List<RegionalChannel> = listOf(
        RegionalChannel("Muara Bungo", "Jambi", "muara-bungo", 42),
        RegionalChannel("Kota Jambi", "Jambi", "kota-jambi", 38),
        RegionalChannel("Merangin", "Jambi", "merangin", 19),
        RegionalChannel("Tebo", "Jambi", "tebo", 16),
        RegionalChannel("Sarolangun", "Jambi", "sarolangun", 14),
        RegionalChannel("Kerinci", "Jambi", "kerinci", 11)
    )

    val breakingAlerts: List<BreakingAlert> = listOf(
        BreakingAlert(
            id = "al_1",
            headline = "Inflasi Muara Bungo Terkendali di Akhir Tahun, Harga Pangan Stabil",
            timeAgo = "12 menit lalu",
            category = "EKONOMI",
            articleId = "nr_001"
        ),
        BreakingAlert(
            id = "al_2",
            headline = "Digitalisasi Layanan Publik dan Transparansi Anggaran Diperkuat",
            timeAgo = "48 menit lalu",
            category = "POLITIK",
            articleId = "nr_002"
        ),
        BreakingAlert(
            id = "al_3",
            headline = "Jembatan Penghubung Antar-Kecamatan Rampung Beroperasi Penuh",
            timeAgo = "2 jam lalu",
            category = "INFRASTRUKTUR",
            articleId = "nr_003"
        )
    )

    val trendingTopics: List<String> = listOf(
        "Muara Bungo",
        "Inflasi Pangan",
        "Transparansi Anggaran",
        "IPM Jambi",
        "Nilai Tukar Petani",
        "Jembatan Baru",
        "UMKM Budaya"
    )
}
