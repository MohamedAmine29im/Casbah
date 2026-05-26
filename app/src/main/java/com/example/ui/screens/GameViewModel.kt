package com.example.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.GameDatabase
import com.example.data.database.GameRepository
import com.example.data.database.LevelProgress
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import android.content.Context
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val database = GameDatabase.getDatabase(application)
    private val repository = GameRepository(database.gameDao())

    private val prefs = application.getSharedPreferences("casbah_escape_prefs", Context.MODE_PRIVATE)

    private val _userPoints = MutableStateFlow(prefs.getInt("user_points", 150)) // 150 start points
    val userPoints: StateFlow<Int> = _userPoints.asStateFlow()

    private val _showHintConfirmDialog = MutableStateFlow(false)
    val showHintConfirmDialog: StateFlow<Boolean> = _showHintConfirmDialog.asStateFlow()

    private val _showInsufficientPointsDialog = MutableStateFlow(false)
    val showInsufficientPointsDialog: StateFlow<Boolean> = _showInsufficientPointsDialog.asStateFlow()

    private val _showAdOverlay = MutableStateFlow(false)
    val showAdOverlay: StateFlow<Boolean> = _showAdOverlay.asStateFlow()

    private val _adCountdown = MutableStateFlow(3)
    val adCountdown: StateFlow<Int> = _adCountdown.asStateFlow()

    private val _showPurchaseOverlay = MutableStateFlow(false)
    val showPurchaseOverlay: StateFlow<Boolean> = _showPurchaseOverlay.asStateFlow()

    fun addPoints(amount: Int) {
        val current = _userPoints.value
        val updated = current + amount
        _userPoints.value = updated
        prefs.edit().putInt("user_points", updated).apply()
    }

    fun spendPoints(amount: Int): Boolean {
        val current = _userPoints.value
        if (current >= amount) {
            val updated = current - amount
            _userPoints.value = updated
            prefs.edit().putInt("user_points", updated).apply()
            return true
        }
        return false
    }

    fun onAttemptHint() {
        if (_userPoints.value >= 50) {
            _showHintConfirmDialog.value = true
        } else {
            _showInsufficientPointsDialog.value = true
        }
    }

    fun confirmSpendPointsForHint(): String? {
        _showHintConfirmDialog.value = false
        if (spendPoints(50)) {
            return getBouqalaHint()
        }
        _showInsufficientPointsDialog.value = true
        return null
    }

    fun cancelHintConfirm() {
        _showHintConfirmDialog.value = false
    }

    fun dismissInsufficientPoints() {
        _showInsufficientPointsDialog.value = false
    }

    fun startAdSimulation(onAdFinished: (String) -> Unit) {
        _showInsufficientPointsDialog.value = false
        _showAdOverlay.value = true
        _adCountdown.value = 3
        viewModelScope.launch {
            while (_adCountdown.value > 0) {
                delay(1000)
                _adCountdown.value -= 1
            }
            _showAdOverlay.value = false
            addPoints(100) // Reward points!
            onAdFinished(getBouqalaHint())
        }
    }

    fun dismissAdSimulation() {
        _showAdOverlay.value = false
    }

    fun startPurchaseSimulation() {
        _showInsufficientPointsDialog.value = false
        _showPurchaseOverlay.value = true
    }

    fun completePurchaseSimulation() {
        _showPurchaseOverlay.value = false
        addPoints(250) // Receive 250 points
    }

    fun cancelPurchaseSimulation() {
        _showPurchaseOverlay.value = false
    }

    // All progress from DB, keeping reactive sync
    val allProgress: StateFlow<List<LevelProgress>> = repository.allProgress
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        viewModelScope.launch {
            repository.initializeDefaultLevelsIfEmpty()
        }
    }

    // Active Game States
    private val _currentLevelId = MutableStateFlow<Int?>(null)
    val currentLevelId: StateFlow<Int?> = _currentLevelId.asStateFlow()

    private val _elapsedSeconds = MutableStateFlow(0L)
    val elapsedSeconds: StateFlow<Long> = _elapsedSeconds.asStateFlow()

    private val _inventory = MutableStateFlow<List<String>>(emptyList())
    val inventory: StateFlow<List<String>> = _inventory.asStateFlow()

    private val _selectedItem = MutableStateFlow<String?>(null)
    val selectedItem: StateFlow<String?> = _selectedItem.asStateFlow()

    private val _hintsUsed = MutableStateFlow(0)
    val hintsUsed: StateFlow<Int> = _hintsUsed.asStateFlow()

    private val _soundEnabled = MutableStateFlow(true)
    val soundEnabled: StateFlow<Boolean> = _soundEnabled.asStateFlow()

    private val _showVictoryDialog = MutableStateFlow(false)
    val showVictoryDialog: StateFlow<Boolean> = _showVictoryDialog.asStateFlow()

    private val _lastScore = MutableStateFlow(0)
    val lastScore: StateFlow<Int> = _lastScore.asStateFlow()

    private val _lastTimeTaken = MutableStateFlow(0L)
    val lastTimeTaken: StateFlow<Long> = _lastTimeTaken.asStateFlow()

    // Screen dialogue alerts
    private val _narrativeText = MutableStateFlow<String>("")
    val narrativeText: StateFlow<String> = _narrativeText.asStateFlow()

    private var timerJob: Job? = null

    // LEVEL 1 PUZZLES:
    // 1. Zellij puzzle: A grid of 4 tiles. Solve by clicking them to rotate, all must match correct orientation (e.g. all 0 degrees)
    private val _level1ZellijRotations = MutableStateFlow(listOf(90, 180, 270, 0))
    val level1ZellijRotations: StateFlow<List<Int>> = _level1ZellijRotations.asStateFlow()
    val level1ZellijSolved: StateFlow<Boolean> = MutableStateFlow(false).apply {
        viewModelScope.launch {
            _level1ZellijRotations.collect { rotations ->
                value = rotations.all { it % 360 == 0 }
            }
        }
    }

    // 2. Teapot puzzle: Sequence matching for Authentic Mint Tea
    // Ideal: 1. Water (ماء), 2. Green Tea (شاي), 3. Fresh Mint (نعناع), 4. Sugar (سكر)
    private val _level1TeaSequence = MutableStateFlow<List<String>>(emptyList())
    val level1TeaSequence: StateFlow<List<String>> = _level1TeaSequence.asStateFlow()
    val level1TeaSolved = MutableStateFlow(false)

    // 3. Cabinet Lock & Chest
    val isLevel1CabinetUnlocked = MutableStateFlow(false)
    val level1ChestPasscodeSolved = MutableStateFlow(false)

    // LEVEL 2 PUZZLES:
    // 1. Spice scale balance: Target is 5 units (e.g. Spices pack [2 units] + Lead weights).
    // We want Spice bowl (Left scale) and Counterweights (Right scale) to balance.
    // Let's make a sliding scale puzzle: Player drags slider to add spices to balance.
    private val _level2ScaleLeft = MutableStateFlow(0) // Spice grams
    val level2ScaleLeft: StateFlow<Int> = _level2ScaleLeft.asStateFlow()
    val level2ScaleSolved = MutableStateFlow(false)

    // 2. Door Pry / Antique drawer: Needs "Copper Spoon"
    val isLevel2DrawerPryUnlocked = MutableStateFlow(false)
    val level2GrandmaCodeActive = MutableStateFlow("") // Target: "1954" (Revolution commencement)
    val level2CodeSolved = MutableStateFlow(false)

    // LEVEL 3 PUZZLES:
    // 1. City monuments matches
    // Algiers -> Monument of Martyrs (مقام الشهيد)
    // Constantine -> Suspension Bridge (جسر سيدي مسيد)
    // Tlemcen -> El Mansourah Tower (صومعة المنصورة)
    // Oran -> Santa Cruz Fort (قلعة سانتا كروز)
    private val _level3Matches = MutableStateFlow(mapOf("Algiers" to "", "Constantine" to "", "Tlemcen" to "", "Oran" to ""))
    val level3Matches: StateFlow<Map<String, String>> = _level3Matches.asStateFlow()
    val level3MapSolved = MutableStateFlow(false)

    // 2. Pocket clock repair & alignment
    val isLevel3ClockRepaired = MutableStateFlow(false)
    private val _level3ClockValue = MutableStateFlow("1200") // Target: "1954" or "1962"
    val level3ClockValue: StateFlow<String> = _level3ClockValue.asStateFlow()
    val level3ClockSolved = MutableStateFlow(false)

    // 3. Vintage scroll magnifier
    val isParchmentInspected = MutableStateFlow(false)

    // Narrative trigger
    fun postNarrative(text: String) {
        _narrativeText.value = text
    }

    fun toggleSound() {
        _soundEnabled.value = !_soundEnabled.value
    }

    // Core Gameplay navigation
    fun startLevel(levelId: Int) {
        _currentLevelId.value = levelId
        _inventory.value = emptyList()
        _selectedItem.value = null
        _elapsedSeconds.value = 0L
        _hintsUsed.value = 0
        _showVictoryDialog.value = false
        _narrativeText.value = when (levelId) {
            1 -> "مرحباً بك في وسط الدار العتيقة بقصبة الجزائر! الدرب مقفل، ابحث عن المفتاح المخفي بين أشجار الياسمين والنحاسيات القديمة."
            2 -> "لقد دخلت المطبخ التقليدي الفسيح! الرائحة زكية ببهارات رأس الحانوت وبخور لالة. جد الخرائط والمفتاح لتهرب."
            3 -> "هذه هي المقصورة السرية التاريخية لمجاهدي القصبة! هنا كُتب البيان الأول وحُفظت خرائط العاصمة السرية بعهد الاستعمار. حل لغز الساعة والخرائط لتتحرر!"
            else -> ""
        }

        // Reset level-specific variables
        resetLevelPuzzles(levelId)

        // Start ticking timer
        startTimer()
    }

    private fun resetLevelPuzzles(levelId: Int) {
        if (levelId == 1) {
            _level1ZellijRotations.value = listOf(90, 180, 270, 90)
            _level1TeaSequence.value = emptyList()
            level1TeaSolved.value = false
            isLevel1CabinetUnlocked.value = false
            level1ChestPasscodeSolved.value = false
        } else if (levelId == 2) {
            _level2ScaleLeft.value = 0
            level2ScaleSolved.value = false
            isLevel2DrawerPryUnlocked.value = false
            level2GrandmaCodeActive.value = ""
            level2CodeSolved.value = false
        } else if (levelId == 3) {
            _level3Matches.value = mapOf("Algiers" to "", "Constantine" to "", "Tlemcen" to "", "Oran" to "")
            level3MapSolved.value = false
            isLevel3ClockRepaired.value = false
            _level3ClockValue.value = "1200"
            level3ClockSolved.value = false
            isParchmentInspected.value = false
        }
    }

    fun exitToMenu() {
        stopTimer()
        _currentLevelId.value = null
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                _elapsedSeconds.value += 1
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    // Inventory operations
    fun pickItem(itemName: String) {
        if (!_inventory.value.contains(itemName)) {
            _inventory.value = _inventory.value + itemName
            postNarrative("لقد وجدت: $itemName! تمت إضافته إلى جعبة الأدوات الخاصة بك.")
        }
    }

    fun selectInventoryItem(itemName: String?) {
        _selectedItem.value = if (_selectedItem.value == itemName) null else itemName
    }

    // Puzzles operations Level 1
    fun rotateZellijTile(index: Int) {
        val list = _level1ZellijRotations.value.toMutableList()
        list[index] = (list[index] + 90) % 360
        _level1ZellijRotations.value = list
        if (list.all { it % 360 == 0 }) {
            postNarrative("رائع! لقد نسقت زليج القصبة البهيّ بشكل صحيح وانفتحت فجوة في الجدار كشفت عن: جرة ماء فخارية قديمة!")
            pickItem("جرة ماء فخارية")
        }
    }

    fun addToTeaSequence(ingredient: String) {
        if (level1TeaSolved.value) return
        val current = _level1TeaSequence.value.toMutableList()
        if (current.contains(ingredient)) {
            postNarrative("لقد وضعت $ingredient بالفعل في الإبريق الفضي!")
            return
        }
        current.add(ingredient)
        _level1TeaSequence.value = current

        // Validate sequence
        val expected = listOf("ماء نقي", "أوراق الشاي الأخضر", "نعناع طازج", "سكر القالب")
        if (current.size == 4) {
            if (current == expected) {
                level1TeaSolved.value = true
                postNarrative("يا لجمال النكهة! لقد أعددت كأس شاي بالنعناع جزائري عاصمي على أصوله! البخار كشف عن كلمة سرية على مرآة النحاس: '1962'.")
            } else {
                _level1TeaSequence.value = emptyList()
                postNarrative("المذاق مرّ أو ناقص! أعد غلي المكونات بالترتيب الجزائري العريق (الماء أولاً، ثم الشاي، ثم النعناع، ثم السكر ليتخمر).")
            }
        }
    }

    fun useBronzeKeyOnCabinet() {
        if (_selectedItem.value == "مفتاح الخزنة البرونزي") {
            isLevel1CabinetUnlocked.value = true
            selectInventoryItem(null)
            _inventory.value = _inventory.value - "مفتاح الخزنة البرونزي"
            postNarrative("فتحت الخزانة الخشبية المرصعة بالعاج! وجدت بداخلها: أوراق الشاي الأخضر وسكر القالب!")
            pickItem("أوراق الشاي الأخضر")
            pickItem("سكر القالب")
        } else {
            postNarrative("الخزانة مقفلة بإحكام! تحتاج لمفتاح برونزي قديم لفتحها.")
        }
    }

    fun submitLevel1ChestCode(code: String) {
        if (code == "1962") {
            level1ChestPasscodeSolved.value = true
            postNarrative("انفتح قفل علبة المجوهرات الفضية! ووجدت بداخلها: مفتاح بوابة وسط الدار الرئيسي!")
            pickItem("مفتاح بوابة الدار")
        } else {
            postNarrative("الرمز خاطئ. ركز جيداً، كلمة السر نُقشت ببخار الشاي على مرآة وسط الدار!")
        }
    }

    fun tryEscapeLevel1() {
        if (_inventory.value.contains("مفتاح بوابة الدار")) {
            completeLevel(1)
        } else {
            postNarrative("البوابة مقفلة بطلباس خشبي ضخم ومخفي، تحتاج إلى مفتاح بوابة الدار!")
        }
    }

    // Puzzles operations Level 2
    fun adjustSpiceWeight(grams: Int) {
        _level2ScaleLeft.value = grams
        if (grams == 150) { // balanced weight target
            level2ScaleSolved.value = true
            postNarrative("ميزان النحاس متوازن تماماً الآن! انفتحت قاعدة الميزان السرية ووجدت بداخلها: مفتاح الصندوق الحجري المنقوش!")
            pickItem("مفتاح الصندوق الحجري")
        }
    }

    fun pryOpenWallDrawer() {
        if (_selectedItem.value == "ملعقة نحاسية قديمة") {
            isLevel2DrawerPryUnlocked.value = true
            selectInventoryItem(null)
            _inventory.value = _inventory.value - "ملعقة نحاسية قديمة"
            postNarrative("باستخدام الملعقة النحاسية، قمت بخلخلة القفل وسحب الدرج السري المتآكل! ووجدت بداخله: كيس بهارات الذهب (رأس الحانوت) ووزن ميزان رصاصي!")
            pickItem("كيس بهارات الذهب")
            pickItem("وزن ميزان رصاصي")
        } else {
            postNarrative("هذا الدرج متآكل وملتصق بالطلاء الجيري، تحتاج أداة معدنية مسطحة وقوية لفتحه بذكاء.")
        }
    }

    fun submitLevel2GrandmaCode(code: String) {
        level2GrandmaCodeActive.value = code
        if (code == "1954") { // Outbreak of the glorious revolution
            level2CodeSolved.value = true
            postNarrative("صوت قفل نحاسي يفتح! انفتحت البوابة الحجرية العتيقة المؤدية إلى مقصورة القيادة!")
            pickItem("مفتاح مقصورة الأسرار")
        }
    }

    fun tryEscapeLevel2() {
        if (_inventory.value.contains("مفتاح مقصورة الأسرار")) {
            completeLevel(2)
        } else {
            postNarrative("البوابة الحديدية مغلقة برموز ميكانيكية، يجب حل لغز بهارات لالة وإدخال سنة الثورة بالمذبح.")
        }
    }

    // Puzzles operations Level 3
    fun matchMonument(city: String, monument: String) {
        val current = _level3Matches.value.toMutableMap()
        current[city] = monument
        _level3Matches.value = current

        // Validate map matches
        val correct = mapOf(
            "Algiers" to "مقام الشهيد",
            "Constantine" to "جسر سيدي مسيد",
            "Tlemcen" to "صومعة المنصورة",
            "Oran" to "قلعة سانتا كروز"
        )
        if (current == correct) {
            level3MapSolved.value = true
            postNarrative("مذهل! لقد وزعت معالم الجزائر على الخريطة العتيقة بدقة متناهية! سقط من خلف الإطار: ترس الساعة اليدوية السري!")
            pickItem("ترس الساعة السري")
        }
    }

    fun useGearOnClock() {
        if (_selectedItem.value == "ترس الساعة السري") {
            isLevel3ClockRepaired.value = true
            selectInventoryItem(null)
            _inventory.value = _inventory.value - "ترس الساعة السري"
            postNarrative("قمت بتركيب الترس النمساوي القديم في مكانه! الآن الساعة تعمل وتكاد عقاربها تدور، يمكنك ضبطها يدوياً.")
        } else {
            postNarrative("يبدو أن بندول الساعة النحاسية الضخمة يفتقد لترس معدني وسيط لتشغيل التروس.")
        }
    }

    fun setClockTime(time: String) {
        _level3ClockValue.value = time
        if (time == "1954") { // The sacred year of the Algerian liberation revolution
            level3ClockSolved.value = true
            postNarrative("توقفت عقارب الساعة ورن جرسها التاريخي بقوة! انفتح جدار سري ليكشف عن بوق الباشا وبداخله: مفتاح الشهب الياقوتي لمدخل الحرية وثيقة الاستقلال العثمانية!")
            pickItem("مفتاح الشهب الياقوتي")
        }
    }

    fun inspectParchment() {
        if (_selectedItem.value == "عدسة مكبرة عتيقة") {
            isParchmentInspected.value = true
            // Provide a hint in the UI narrative
            postNarrative("نظرت عبر العدسة المكبرة ورأيت كتابة صغيرة مخفية: 'تضبط الساعة التاريخية على سنة انطلاق الثورة التحريرية العظمى (1954) لتكشف مخدع مفتاح الغزال الياقوتي!'")
        } else {
            postNarrative("هذا المخطوط قديم ومكتوب بحبر دقيق وباهت للغاية، تحتاج لعدسة مكبرة لقراءة تفاصيله السرية.")
        }
    }

    fun tryEscapeLevel3() {
        if (_inventory.value.contains("مفتاح الشهب الياقوتي")) {
            completeLevel(3)
        } else {
            postNarrative("مخرج القصبة مغلق بأبواب ضخمة حديدية، لفتحها تحتاج لتعليق مفتاح الشهب الياقوتي في مسمار الباب العثماني!")
        }
    }

    // Hint system triggers Bouqala riddles based on the current room
    fun getBouqalaHint(): String {
        _hintsUsed.value += 1
        return when (_currentLevelId.value) {
            1 -> {
                when {
                    !isLevel1CabinetUnlocked.value -> "البوقالة تقول: 'يا مالك الساروت، افتح لي لبيبان...' ابحث بين أوراق الياسمين، هناك مفتاح برونزي يفتح الخزانة الجانبية."
                    !level1TeaSolved.value -> "البوقالة تقول: 'أتاي النحاس بالنعناع الفواح، يداوي لجراح...' رتب خطوات الشاي العاصمي: اسكب الماء النقي أولاً، ثم أضف الشاي، ثم النعناع الطازج، ثم سكر القالب."
                    else -> "البوقالة تقول: 'حرر الطير من قفصو...' استعمل سنة استقلال الجزائر الحبيبة (1962) لفتح الكنز الأخير الفضي!"
                }
            }
            2 -> {
                when {
                    !isLevel2DrawerPryUnlocked.value -> "البوقالة تقول: 'المغرف النحاسية تفتح الفرحية...' التقط الملعقة النحاسية المعلقة، واستعن بها لخلخلة الدرج السفلي المتآكل."
                    !level2ScaleSolved.value -> "البوقالة تقول: 'وزّن غرام الحب بعدل وصواب...' اسحب المؤشر ليكون وزن بهارات رأس الحانوت الذهبية ووزن الرصاص متساوين عند 150 غراماً تماماً بالميزان."
                    else -> "البوقالة تقول: 'جاهد يا بن بلادي...' أدخل سنة انطلاق الثورة الجزائرية التحريرية (1954) بمذبح Grandma لفتح بوابة المخرج السري."
                }
            }
            3 -> {
                when {
                    !level3MapSolved.value -> "البوقالة تقول: 'بلادنا زينة المعالم والآثار...' طابق مقام الشهيد مع الجزائر العاصمة، وجسر سيدي مسيد مع قسنطينة البهية، وصومعة المنصورة مع تلمسان التاريخ، وقلعة سانتا كروز مع وهران الباهية."
                    !isLevel3ClockRepaired.value -> "البوقالة تقول: 'دوران الزمان يحالف الشجعان...' استخدم الترس الفضي الذي سقط من الخريطة القديمة لتصليح تروس الساعة الجدارية."
                    !isParchmentInspected.value -> "البوقالة تقول: 'قرا كتابك يا فطن...' افتح الدرج والتقط العدسة المكبرة العتيقة واقترب بها من المخطوط التاريخي لقراءة السر."
                    else -> "البوقالة تقول: 'عام الثورة يعلي الراية الخضرا...' اضبط بندول وعقارب الساعة عند السنة المجيدة 1954 ليفتح المخدع السري بمفتاح الشهب الياقوتي."
                }
            }
            else -> "مرحباً بك في ألعاب القصبة العتيقة!"
        }
    }

    private fun completeLevel(levelId: Int) {
        stopTimer()
        val timeTaken = _elapsedSeconds.value
        _lastTimeTaken.value = timeTaken

        // Calculate score
        // Base score 1000, subtract points for time and hints used
        val penalty = (timeTaken * 2) + (_hintsUsed.value * 100)
        val score = (1500 - penalty).coerceAtLeast(300).toInt()
        _lastScore.value = score

        // Award points to the user's persistent balance
        addPoints(score)

        _showVictoryDialog.value = true

        viewModelScope.launch {
            // Save state in Database
            val list = allProgress.value
            val currentProgress = list.find { it.levelId == levelId }
            if (currentProgress != null) {
                val updated = currentProgress.copy(
                    isCompleted = true,
                    bestTimeSeconds = if (currentProgress.bestTimeSeconds == 0L) timeTaken else minOf(currentProgress.bestTimeSeconds, timeTaken),
                    score = maxOf(currentProgress.score, score),
                    hintsUsed = _hintsUsed.value
                )
                repository.saveLevelProgress(updated)
            }

            // Unlock next level (if any)
            if (levelId < 3) {
                repository.unlockLevel(levelId + 1)
            }
        }
    }

    fun dismissVictory() {
        _showVictoryDialog.value = false
        exitToMenu()
    }
}
