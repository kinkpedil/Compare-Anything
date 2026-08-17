package com.example.ui.util

enum class AppLanguage(val code: String, val displayName: String) {
    INDONESIAN("id", "Bahasa Indonesia"),
    ENGLISH("en", "English")
}

enum class AppThemeMode(val titleEn: String, val titleId: String) {
    SYSTEM("System Default", "Default Sistem"),
    LIGHT("Light Mode", "Mode Terang"),
    DARK("Dark Mode", "Mode Gelap")
}

class Strings(val lang: AppLanguage) {
    val appTitle: String = "Compare Anything"
    val tagline: String = if (lang == AppLanguage.INDONESIAN) 
        "Compare anything. Understand everything." 
        else "Compare anything. Understand everything."

    val appDescription: String = if (lang == AppLanguage.INDONESIAN)
        "Masukkan apa saja yang ingin kamu bandingkan, lalu biarkan AI menjelaskan perbedaannya dan membantu menentukan pilihan."
        else "Enter anything you want to compare, and let AI analyze the differences and help make the best decision."

    val navHome: String = if (lang == AppLanguage.INDONESIAN) "Beranda" else "Home"
    val navHistory: String = if (lang == AppLanguage.INDONESIAN) "Riwayat" else "History"
    val navFavorites: String = if (lang == AppLanguage.INDONESIAN) "Favorit" else "Favorites"
    val navSettings: String = if (lang == AppLanguage.INDONESIAN) "Pengaturan" else "Settings"

    val compareOptionA: String = if (lang == AppLanguage.INDONESIAN) "Pilihan 1" else "Compare A"
    val compareOptionB: String = if (lang == AppLanguage.INDONESIAN) "Pilihan 2" else "Compare B"
    fun optionLabel(index: Int): String = if (lang == AppLanguage.INDONESIAN) "Pilihan ${index + 1}" else "Option ${index + 1}"

    val placeholderA: String = if (lang == AppLanguage.INDONESIAN) "Contoh: iPhone 16" else "e.g. iPhone 16"
    val placeholderB: String = if (lang == AppLanguage.INDONESIAN) "Contoh: Samsung Galaxy S25" else "e.g. Samsung Galaxy S25"
    val placeholderOption: String = if (lang == AppLanguage.INDONESIAN) "Contoh: Google Pixel 9" else "e.g. Google Pixel 9"

    val addOption: String = if (lang == AppLanguage.INDONESIAN) "+ Tambah Pilihan" else "+ Add option"
    val removeOption: String = if (lang == AppLanguage.INDONESIAN) "Hapus" else "Remove"

    val contextHeader: String = if (lang == AppLanguage.INDONESIAN) "Apa yang penting untukmu?" else "What matters to you?"
    val contextOptional: String = if (lang == AppLanguage.INDONESIAN) "(Opsional)" else "(Optional)"
    val contextPlaceholder: String = if (lang == AppLanguage.INDONESIAN) 
        "Contoh: budget terbatas, sering foto, untuk kuliah, gaming, durability…" 
        else "e.g. tight budget, high quality camera, for college, gaming, durability…"

    val quickContextChips: List<String> = if (lang == AppLanguage.INDONESIAN) listOf(
        "Budget terbatas", "Kamera & Foto", "Gaming & Performa", "Kuliah / Kerja", "Daya tahan baterai"
    ) else listOf(
        "Limited budget", "Camera & Photos", "Gaming & Performance", "College / Work", "Battery life"
    )

    val quickComparisonPresets: List<Pair<String, List<String>>> = if (lang == AppLanguage.INDONESIAN) listOf(
        "iPhone 16 vs Galaxy S25" to listOf("iPhone 16", "Samsung Galaxy S25"),
        "Kuliah vs Kerja" to listOf("Kuliah", "Langsung Kerja"),
        "Python vs Java" to listOf("Python", "Java"),
        "Belajar Pagi vs Malam" to listOf("Belajar Pagi", "Belajar Malam")
    ) else listOf(
        "iPhone 16 vs Galaxy S25" to listOf("iPhone 16", "Samsung Galaxy S25"),
        "College vs Career" to listOf("College Degree", "Immediate Work"),
        "Python vs Java" to listOf("Python", "Java"),
        "Morning vs Night Study" to listOf("Morning Study", "Night Study")
    )

    val compareButton: String = if (lang == AppLanguage.INDONESIAN) "Bandingkan →" else "Compare →"

    val loadingSteps: List<String> = if (lang == AppLanguage.INDONESIAN) listOf(
        "AI sedang membandingkan…",
        "Menganalisis perbedaan…",
        "Menemukan pilihan terbaik…"
    ) else listOf(
        "AI is comparing…",
        "Analyzing differences…",
        "Finding the best choice…"
    )

    val validationMinTwoItems: String = if (lang == AppLanguage.INDONESIAN) 
        "Masukkan minimal 2 pilihan yang ingin dibandingkan." 
        else "Please enter at least 2 options to compare."

    val bestOverall: String = if (lang == AppLanguage.INDONESIAN) "Pemenang Utama" else "Best Overall"
    val comparisonScore: String = if (lang == AppLanguage.INDONESIAN) "Skor Perbandingan" else "Comparison Score"
    val sectionWhy: String = if (lang == AppLanguage.INDONESIAN) "Mengapa?" else "Why?"
    val strengthsAndWeaknesses: String = if (lang == AppLanguage.INDONESIAN) "Kelebihan & Kekurangan" else "Strengths & Weaknesses"
    val strengths: String = if (lang == AppLanguage.INDONESIAN) "Kelebihan" else "Strengths"
    val weaknesses: String = if (lang == AppLanguage.INDONESIAN) "Kekurangan" else "Weaknesses"
    val bestFor: String = if (lang == AppLanguage.INDONESIAN) "Paling Cocok Untuk" else "Best For"
    val finalVerdict: String = if (lang == AppLanguage.INDONESIAN) "Kesimpulan Akhir" else "Final Verdict"
    val howeverScenario: String = if (lang == AppLanguage.INDONESIAN) "Namun Demikian…" else "However…"

    val askAiSection: String = if (lang == AppLanguage.INDONESIAN) "Tanya AI tentang perbandingan ini" else "Ask AI about this comparison"
    val askAiPlaceholder: String = if (lang == AppLanguage.INDONESIAN) "Ketik pertanyaanmu di sini..." else "Ask a question about this comparison..."
    val sendButton: String = if (lang == AppLanguage.INDONESIAN) "Kirim" else "Send"
    val aiThinking: String = if (lang == AppLanguage.INDONESIAN) "AI sedang berpikir..." else "AI is thinking..."

    val presetQuestions: List<String> = if (lang == AppLanguage.INDONESIAN) listOf(
        "Mana yang lebih cocok untuk mahasiswa?",
        "Bagaimana jika budget saya terbatas?",
        "Mana yang lebih bagus untuk jangka panjang?",
        "Apa kekurangan terbesar dari masing-masing pilihan?",
        "Kenapa kamu memilih pemenang tersebut?"
    ) else listOf(
        "Which one is better for students?",
        "What if my budget is limited?",
        "Which one is better for longevity?",
        "What are the biggest disadvantages?",
        "Why did you choose the winner?"
    )

    val shareResult: String = if (lang == AppLanguage.INDONESIAN) "Bagikan Hasil" else "Share Result"
    val compareSomethingElse: String = if (lang == AppLanguage.INDONESIAN) "Bandingkan Hal Lain" else "Compare Something Else"

    val historyTitle: String = if (lang == AppLanguage.INDONESIAN) "Riwayat Perbandingan" else "Comparison History"
    val emptyHistoryTitle: String = if (lang == AppLanguage.INDONESIAN) "Belum Ada Riwayat" else "No History Yet"
    val emptyHistorySubtitle: String = if (lang == AppLanguage.INDONESIAN) "Riwayat perbandingan kamu akan muncul di sini." else "Your comparisons will appear here."
    val clearHistory: String = if (lang == AppLanguage.INDONESIAN) "Hapus Riwayat" else "Clear History"
    val clearHistoryConfirm: String = if (lang == AppLanguage.INDONESIAN) 
        "Apakah kamu yakin ingin menghapus semua riwayat perbandingan?" 
        else "Are you sure you want to clear all comparison history?"
    val cancel: String = if (lang == AppLanguage.INDONESIAN) "Batal" else "Cancel"
    val delete: String = if (lang == AppLanguage.INDONESIAN) "Hapus" else "Delete"

    val favoritesTitle: String = if (lang == AppLanguage.INDONESIAN) "Perbandingan Favorit" else "Favorite Comparisons"
    val emptyFavoritesTitle: String = if (lang == AppLanguage.INDONESIAN) "Belum Ada Favorit" else "No Favorites Yet"
    val emptyFavoritesSubtitle: String = if (lang == AppLanguage.INDONESIAN) "Simpan perbandingan yang ingin kamu lihat lagi." else "Save comparisons you want to revisit."

    val settingsTitle: String = if (lang == AppLanguage.INDONESIAN) "Pengaturan" else "Settings"
    val themeHeader: String = if (lang == AppLanguage.INDONESIAN) "Tampilan & Tema" else "Appearance & Theme"
    val languageHeader: String = if (lang == AppLanguage.INDONESIAN) "Bahasa Aplikasi" else "Application Language"
    val aiEngineHeader: String = if (lang == AppLanguage.INDONESIAN) "Mesin AI" else "AI Engine"
    val aiEngineDesc: String = if (lang == AppLanguage.INDONESIAN) 
        "Ditenagai oleh Gemini 3.5 Flash dengan structured reasoning multi-kategori dan analisis kontekstual." 
        else "Powered by Gemini 3.5 Flash with structured multi-category reasoning and contextual decision analysis."
    val aboutHeader: String = if (lang == AppLanguage.INDONESIAN) "Tentang Compare Anything" else "About Compare Anything"
    val aboutDesc: String = if (lang == AppLanguage.INDONESIAN)
        "Compare Anything adalah asisten keputusan cerdas berbasis AI untuk membandingkan produk, ide, karier, tempat, dan teknologi secara objektif, mendalam, dan relevan dengan kebutuhanmu."
        else "Compare Anything is an intelligent AI decision assistant designed to compare products, ideas, careers, places, and tech objectively and contextually."
    val privacyHeader: String = if (lang == AppLanguage.INDONESIAN) "Privasi & Penyimpanan Lokal" else "Privacy & Local Storage"
    val privacyDesc: String = if (lang == AppLanguage.INDONESIAN)
        "Semua riwayat perbandingan disimpan secara aman di perangkat lokal menggunakan Room Database."
        else "All comparison records are stored securely on-device using Room Database."

    val tryAgain: String = if (lang == AppLanguage.INDONESIAN) "Coba Lagi" else "Try Again"
    val copiedToClipboard: String = if (lang == AppLanguage.INDONESIAN) "Disalin ke clipboard" else "Copied to clipboard"
    val shareHeader: String = if (lang == AppLanguage.INDONESIAN) "Hasil Perbandingan Compare Anything" else "Compare Anything Result"
}
