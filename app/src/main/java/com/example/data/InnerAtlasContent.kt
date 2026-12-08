package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CrownLavender
import com.example.ui.theme.GardenTeal
import com.example.ui.theme.IndigoAccent
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPink
import com.example.ui.theme.RootRed
import com.example.ui.theme.SolarGold
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.WarmOrange

enum class PlanetSurfaceStyle {
    TERRESTRIAL,
    BANDED,
    ICY,
    MOLTEN
}

data class UniverseWorld(
    val id: String,
    val title: String,
    val description: String,
    val color: Color,
    val position: Triple<Float, Float, Float>,
    val radius: Float,
    val surfaceStyle: PlanetSurfaceStyle,
    val hasRing: Boolean = false
)

data class QuizQuestion(
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int
)

data class ChakraSpace(
    val title: String,
    val shortTitle: String,
    val prompt: String,
    val journalPrompt: String,
    val lesson: String,
    val color: Color
)

data class SacredGeometryForm(
    val title: String,
    val summary: String
)

data class HumanDesignCenter(
    val name: String,
    val theme: String,
    val color: Color
)

data class GuidedStage(
    val id: String,
    val title: String,
    val detail: String,
    val actionLabel: String,
    val routeTarget: String
)

data class DailyFocus(
    val title: String,
    val detail: String,
    val actionLabel: String,
    val targetKey: String
)

object InnerAtlasContent {

    val UNIVERSE_WORLDS = listOf(
        UniverseWorld("inner_core", "Inner Core", "Your profile, interests, learning goals and personal starting point.", SolarGold, Triple(0f, 0f, 0f), 1.15f, PlanetSurfaceStyle.MOLTEN),
        UniverseWorld("chakra", "Seven Chakra Worlds", "Explore seven chakra traditions through color, symbolism and reflection.", NeonPink, Triple(-4.8f, 2.0f, 0f), 0.78f, PlanetSurfaceStyle.TERRESTRIAL),
        UniverseWorld("cosmic", "Cosmic Knowledge", "Explore astrology, numerology and celestial cycles as symbolic traditions.", IndigoAccent, Triple(-2.8f, 4.4f, 0f), 0.78f, PlanetSurfaceStyle.BANDED, hasRing = true),
        UniverseWorld("human_design", "Human Design", "Learn the BodyGraph vocabulary and record notes from a source you trust.", CrownLavender, Triple(1.0f, 4.8f, 0f), 0.78f, PlanetSurfaceStyle.TERRESTRIAL),
        UniverseWorld("resonance", "Resonance Galaxy", "Discover frequency, sound waves and the modern Solfeggio tradition.", NeonCyan, Triple(4.4f, 2.8f, 0f), 0.78f, PlanetSurfaceStyle.BANDED, hasRing = true),
        UniverseWorld("growth", "Growth World", "Review your completed lessons, learning progress and milestones.", NeonGreen, Triple(4.8f, -1.8f, 0f), 0.78f, PlanetSurfaceStyle.BANDED, hasRing = true),
        UniverseWorld("geometry", "Sacred Geometry", "Explore geometric forms, symmetry, patterns and cultural symbolism.", WarmOrange, Triple(2.0f, -4.5f, 0f), 0.78f, PlanetSurfaceStyle.TERRESTRIAL),
        UniverseWorld("moon", "Moon Observatory", "Learn lunar phases and keep observations in your lunar journal.", StarlightMuted, Triple(-2.0f, -4.5f, 0f), 0.78f, PlanetSurfaceStyle.ICY),
        UniverseWorld("library", "Wisdom Library", "Browse beginner terminology and educational introductions to traditions.", RootRed, Triple(-4.5f, -2.2f, 0f), 0.78f, PlanetSurfaceStyle.ICY),
        UniverseWorld("garden", "Growth Garden", "A reflective space representing the progress you make as you learn.", GardenTeal, Triple(0f, -6.0f, 0f), 0.78f, PlanetSurfaceStyle.TERRESTRIAL)
    )

    val SIGNS = listOf(
        "Aries", "Taurus", "Gemini", "Cancer", "Leo", "Virgo",
        "Libra", "Scorpio", "Sagittarius", "Capricorn", "Aquarius", "Pisces"
    )

    val PLANETS = listOf(
        "Sun", "Moon", "Mercury", "Venus", "Mars",
        "Jupiter", "Saturn", "Uranus", "Neptune", "Pluto"
    )

    val PLANET_ROLES = mapOf(
        "Sun" to "identity and vitality",
        "Moon" to "emotional needs and instincts",
        "Mercury" to "thinking and communication",
        "Venus" to "connection and values",
        "Mars" to "drive and assertion",
        "Jupiter" to "growth and meaning",
        "Saturn" to "responsibility and boundaries",
        "Uranus" to "change and originality",
        "Neptune" to "imagination and ideals",
        "Pluto" to "depth and transformation"
    )

    val SIGN_ELEMENTS = mapOf(
        "Aries" to "fire", "Leo" to "fire", "Sagittarius" to "fire",
        "Taurus" to "earth", "Virgo" to "earth", "Capricorn" to "earth",
        "Gemini" to "air", "Libra" to "air", "Aquarius" to "air",
        "Cancer" to "water", "Scorpio" to "water", "Pisces" to "water"
    )

    val ELEMENT_THEMES = mapOf(
        "fire" to "enthusiasm, initiative and inspiration",
        "earth" to "practicality, patience and tangible results",
        "air" to "ideas, communication and perspective",
        "water" to "feeling, intuition and emotional connection"
    )

    val SIGN_MODES = mapOf(
        "Aries" to "cardinal", "Cancer" to "cardinal", "Libra" to "cardinal", "Capricorn" to "cardinal",
        "Taurus" to "fixed", "Leo" to "fixed", "Scorpio" to "fixed", "Aquarius" to "fixed",
        "Gemini" to "mutable", "Virgo" to "mutable", "Sagittarius" to "mutable", "Pisces" to "mutable"
    )

    val MODE_THEMES = mapOf(
        "cardinal" to "initiating and starting",
        "fixed" to "sustaining and deepening",
        "mutable" to "adapting and transitioning"
    )

    val HOUSE_NAMES = listOf(
        "Self and beginnings",
        "Resources and values",
        "Learning and communication",
        "Home and roots",
        "Creativity and play",
        "Routines and service",
        "Partnerships",
        "Shared resources and change",
        "Beliefs and exploration",
        "Work and public life",
        "Friends and community",
        "Rest and inner life"
    )

    val COURSES = linkedMapOf(
        "Numerology" to listOf(
            "Numerology is a symbolic tradition that interprets numbers. It is a reflective practice, not a scientific personality test.",
            "A common Life Path method adds the digits of your birth date and reduces the total, sometimes preserving 11, 22 and 33.",
            "Use number meanings as prompts for reflection, not fixed descriptions of who you are."
        ),
        "Astrology" to listOf(
            "Astrology is a historical symbolic tradition. Its personality claims are not established scientific measurements.",
            "The twelve zodiac signs are one layer of a chart. Planets, houses and aspects add context.",
            "Sun, Moon and Rising are often called the Big Three. The Ascendant depends strongly on birth time and location."
        ),
        "Birth Charts" to listOf(
            "A natal chart maps celestial positions for a specific moment and location.",
            "Planets describe symbolic functions, signs describe style, and houses describe areas of life in traditional interpretations.",
            "Accurate chart placements require a reliable ephemeris and verified birth time and location. This notebook lets you record placements from a chart source you trust."
        ),
        "Human Design" to listOf(
            "Human Design is a modern esoteric system combining ideas from several traditions.",
            "Its BodyGraph includes centers and channels interpreted symbolically by practitioners.",
            "Treat a reading as a reflection framework, not a diagnosis or fixed identity."
        ),
        "Chakras" to listOf(
            "Chakra teachings arise from South Asian spiritual traditions; models vary across traditions.",
            "A popular modern model presents seven centers from root to crown.",
            "Use the prompts as mindful reflection, not medical treatment."
        ),
        "Frequencies" to listOf(
            "Frequency is the number of repeating cycles per second, measured in hertz (Hz).",
            "Sound can influence mood and attention differently for different people.",
            "Claims that a specific frequency cures illness are not established."
        ),
        "Meditation" to listOf(
            "Meditation trains attention. You do not need to empty your mind.",
            "Choose breath, sound or the feeling of your feet as an anchor.",
            "Begin with a few minutes and return gently when attention wanders."
        ),
        "Lunar Cycles" to listOf(
            "Moon phases arise from our changing view of the Moon's sunlit half.",
            "The familiar sequence includes new, crescent, quarter, gibbous and full phases, waxing and waning.",
            "Some traditions use lunar phases for reflection. They are not fertility predictions or contraception."
        )
    )

    val QUIZZES = mapOf(
        "Numerology" to QuizQuestion("What is commonly used to calculate a Life Path number?", listOf("Birth date", "Favorite color", "Current address"), 0),
        "Astrology" to QuizQuestion("Which chart point especially depends on exact birth time?", listOf("Ascendant", "Calendar year", "Zodiac name"), 0),
        "Birth Charts" to QuizQuestion("What information defines a natal chart moment?", listOf("Date, time and location", "Favorite number and color", "Current job"), 0),
        "Human Design" to QuizQuestion("How should a Human Design reading be approached?", listOf("As reflection", "As a medical test", "As an unchangeable rule"), 0),
        "Chakras" to QuizQuestion("Do chakra models vary across traditions?", listOf("Yes", "No", "They are medical diagnoses"), 0),
        "Frequencies" to QuizQuestion("What unit measures frequency?", listOf("Hertz", "Liters", "Celsius"), 0),
        "Meditation" to QuizQuestion("What do you do when attention wanders?", listOf("Gently return", "Criticize yourself", "Give up"), 0),
        "Lunar Cycles" to QuizQuestion("What causes Moon phases?", listOf("Changing view of its sunlit half", "Moon changing shape", "Earth shadow every night"), 0)
    )

    val GLOSSARY = linkedMapOf(
        "Ascendant" to "Also called the Rising sign: the zodiac sign appearing on the eastern horizon at birth. In astrology it depends on birth time and location.",
        "Aspect" to "An angular relationship between two planets in an astrology chart, interpreted symbolically.",
        "Birth chart" to "A map of planetary positions for a particular date, time and place.",
        "BodyGraph" to "The diagram used in Human Design to display centers, channels and gates.",
        "Chakra" to "A Sanskrit-derived term used in several South Asian spiritual traditions for an energy center; meanings and models differ by tradition.",
        "Ephemeris" to "A table or data source listing the positions of celestial bodies over time.",
        "Element" to "In astrology, one of four symbolic groupings: fire, earth, air or water.",
        "Cardinal" to "An astrology modality traditionally associated with initiating action.",
        "Fixed" to "An astrology modality traditionally associated with sustaining or stabilizing.",
        "Mutable" to "An astrology modality traditionally associated with adapting or changing.",
        "Frequency" to "The number of repeating cycles per second, measured in hertz (Hz).",
        "Gate" to "In Human Design, one of 64 symbolic divisions associated with the I Ching hexagrams.",
        "Hertz (Hz)" to "The unit of frequency: one cycle per second.",
        "House" to "One of twelve divisions of an astrology chart, traditionally associated with a life area.",
        "Human Design" to "A modern spiritual self-reflection system that combines elements from several traditions.",
        "Life Path" to "A numerology number commonly calculated from the digits of a birth date.",
        "Master number" to "In some numerology methods, 11, 22 and 33 are retained rather than reduced to a single digit.",
        "Meditation" to "A practice of training attention and awareness; it does not require stopping thoughts.",
        "Moon phase" to "The appearance of the Moon's sunlit portion from Earth as the Moon orbits our planet.",
        "Natal" to "Relating to the moment of birth; a natal chart is a birth chart.",
        "Planet" to "In astrology, a chart factor such as the Sun or Moon, each given a symbolic role.",
        "Retrograde" to "An apparent backward motion of a planet as seen from Earth; it is an observational perspective effect.",
        "Sign" to "One of the twelve zodiac divisions used in Western astrology.",
        "Synastry" to "An astrology practice that compares two birth charts; it is a symbolic tradition, not a compatibility test.",
        "Waxing" to "The part of the lunar cycle when the visible illuminated portion of the Moon is growing.",
        "Waning" to "The part of the lunar cycle when the visible illuminated portion of the Moon is shrinking.",
        "Zodiac" to "The band of sky divided into twelve signs in Western astrology."
    )

    val CHAKRA_SPACES = listOf(
        ChakraSpace("Root · Grounding", "Root • grounding", "What helps you feel safe, supported and steady?", "What helps you feel safe and steady?", "Traditionally associated with grounding, stability and belonging.", RootRed),
        ChakraSpace("Sacral · Creativity", "Sacral • creativity", "Where could you invite playfulness or creative flow?", "What helps you feel creative?", "Traditionally associated with creativity, feeling and flow.", WarmOrange),
        ChakraSpace("Solar Plexus · Confidence", "Solar plexus • confidence", "What is one small choice that would help you feel capable?", "Where would more confidence help?", "Traditionally associated with confidence, agency and personal will.", SolarGold),
        ChakraSpace("Heart · Compassion", "Heart • compassion", "How could you offer kindness to yourself today?", "How can you show compassion?", "Traditionally associated with compassion, care and connection.", NeonGreen),
        ChakraSpace("Throat · Expression", "Throat • expression", "What would you like to express clearly and respectfully?", "What would you like to express?", "Traditionally associated with communication and expression.", NeonCyan),
        ChakraSpace("Third Eye · Insight", "Third eye • insight", "What perspective might you not have considered yet?", "What perspective might you be missing?", "Traditionally associated with insight, imagination and perspective.", IndigoAccent),
        ChakraSpace("Crown · Meaning", "Crown • meaning", "What gives your life a sense of meaning or connection?", "What gives your day meaning?", "Traditionally associated with meaning, awareness and spiritual connection.", CrownLavender)
    )

    val SACRED_GEOMETRY_FORMS = listOf(
        SacredGeometryForm("Vesica Piscis", "Formed by two equal circles whose centers lie on each other's circumferences. Geometrically it produces an exact 1:sqrt(3) proportion used in classical architecture and medieval art."),
        SacredGeometryForm("Seed of Life", "Seven overlapping circles arranged with six-fold rotational symmetry. In many decorative traditions it illustrates how equal circles pack cleanly around a center."),
        SacredGeometryForm("Metatron's Lattice", "A 13-circle lattice connecting inner and outer six-fold rings. Artists and mathematicians use this grid to project regular polygons and polyhedral silhouettes in 2D."),
        SacredGeometryForm("Golden Spiral Approximation", "Quarter-circle arcs drawn inside consecutive Fibonacci squares (1, 1, 2, 3, 5, 8, 13). Successive ratios approach the golden ratio (~1.618), a familiar growth proportion in phyllotaxis and art.")
    )

    val HUMAN_DESIGN_CENTERS = listOf(
        HumanDesignCenter("Head", "Inspiration, questions and mental pressure", CrownLavender),
        HumanDesignCenter("Ajna", "Conceptualizing and forming perspectives", IndigoAccent),
        HumanDesignCenter("Throat", "Expression and communication", NeonCyan),
        HumanDesignCenter("G / Identity", "Direction, identity and love", NeonGreen),
        HumanDesignCenter("Heart / Ego", "Willpower, promises and material drive", SolarGold),
        HumanDesignCenter("Solar Plexus", "Emotional awareness and waves", WarmOrange),
        HumanDesignCenter("Spleen", "Instinct, intuition and wellbeing themes", RootRed),
        HumanDesignCenter("Sacral", "Life-force energy and response", WarmOrange),
        HumanDesignCenter("Root", "Pressure, drive and momentum", RootRed)
    )

    val GUIDED_STAGES = listOf(
        GuidedStage("profile", "1 · Set up your personal profile", "Add your name and, if you choose, your birth date, birth time, birthplace and time zone. These details help organize your learning; they are not required to explore the app.", "Open my profile", "profile"),
        GuidedStage("numerology", "2 · Discover numerology", "Learn what a Life Path number is, how a common calculation works, and how to use it as a reflection prompt.", "Begin numerology", "course:Numerology"),
        GuidedStage("astrology", "3 · Explore astrology", "Start with the zodiac signs, planets and the Big Three. Your chart notebook lets you record placements from a trusted chart source.", "Begin astrology", "course:Astrology"),
        GuidedStage("birth_charts", "4 · Understand birth charts", "Learn how planets, signs, houses and aspects fit together. This version is a learning notebook and does not calculate chart positions.", "Open birth-chart lessons", "course:Birth Charts"),
        GuidedStage("chakras", "5 · Explore chakras", "Meet the seven chakra themes and use the private journal for personal reflection. Chakra meanings vary across traditions.", "Open chakra journal", "chakra"),
        GuidedStage("explore", "6 · Continue at your own pace", "Explore Human Design, frequencies, meditation and lunar cycles. Complete lessons and quizzes to build your progress dashboard.", "Explore all learning paths", "home")
    )

    val DAILY_FOCUSES = listOf(
        DailyFocus("Numerology · Notice a pattern", "Review the meaning and calculation method of a Life Path number. Ask which parts feel useful and which do not.", "Open numerology", "Numerology"),
        DailyFocus("Astrology · Learn one symbol", "Choose one planet or zodiac sign in your chart notebook and explore its traditional symbolic meaning.", "Open astrology", "Astrology"),
        DailyFocus("Chakras · Pause and reflect", "Choose one chakra reflection prompt. Treat it as a mindfulness exercise, not a medical assessment.", "Open chakra journal", "chakra"),
        DailyFocus("Human Design · Explore a center", "Review one of the nine centers in your BodyGraph notebook and record a question you want to understand.", "Open Human Design", "Human Design"),
        DailyFocus("Sound · Understand frequency", "Explore cycles per second and wavelength in the frequency lab. No tone playback or healing claim is implied.", "Open frequency explorer", "Frequencies"),
        DailyFocus("Lunar cycles · Observe change", "Check the approximate Moon phase for a date and note what you would like to learn about the lunar cycle.", "Open lunar calendar", "Lunar Cycles")
    )
}
