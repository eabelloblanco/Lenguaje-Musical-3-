package com.example.music

import com.example.music.Clef.BASS
import com.example.music.Clef.TREBLE
import com.example.music.KeySignature.*
import com.example.music.Meter.*
import com.example.music.Period.*

/**
 * Exercises 60 to 108 (49 curated real-repertoire works across Baroque, Classical,
 * Romantic, and Spanish Traditional styles — completing 6/8, 9/8, and all 18 pieces in 12/8).
 */
internal fun repertoireSpecsPartB(): List<RepertoireSpec> = listOf(
    // ==================== 6/8 (14 ejercicios -> total 18 con ej. 3, 9, 58, 59) ====================
    RepertoireSpec(
        60, "ex_60", "Giga de la Suite en Re (HWV 349)", "Música Acuática", "G. F. Händel",
        BAROQUE, null, SIX_EIGHT, TREBLE, D_MAJOR, true, "ABACA", 62, "Allegro",
        intArrayOf(0, 2, 4, 4, 5, 4, 2, 0), intArrayOf(4, 3, 2, 1, 2, 4, 5, 4), intArrayOf(5, 4, 2, 0), 2, 0,
        "Danza compuesta en Re Mayor con balanceo ternario y dosillos contrastantes."
    ),
    RepertoireSpec(
        61, "ex_61", "Rondeau (Abdelazer, Z. 570 · 6/8)", "Adaptación compuesta", "H. Purcell",
        BAROQUE, null, SIX_EIGHT, BASS, D_MINOR, true, "ABACA", 56, "Moderato",
        intArrayOf(0, 2, 4, 3, 2, 1, 0, 2), intArrayOf(3, 4, 5, 4, 2, 1, 2, 4), intArrayOf(2, 1, 0, 0), 3, 2,
        "Adaptación en 6/8 del célebre tema barroco en Re menor en Clave de Fa."
    ),
    RepertoireSpec(
        62, "ex_62", "El Otoño · La Caza (Op. 8 n.º 3)", "Las Cuatro Estaciones", "A. Vivaldi",
        BAROQUE, null, SIX_EIGHT, BASS, F_MAJOR, true, "AABA", 64, "Allegro",
        intArrayOf(0, 0, 2, 4, 4, 2, 1, 0), intArrayOf(4, 5, 4, 2, 3, 4, 5, 4), intArrayOf(2, 1, 0, 0), 4, 0,
        "Llamadas de trompa de caza en Fa Mayor (1♭) en registro de bombardino y fagot."
    ),
    RepertoireSpec(
        63, "ex_63", "Aria de Papageno (La Flauta Mágica)", "Der Vogelfänger bin ich ja · 6/8", "W. A. Mozart",
        CLASSICAL, null, SIX_EIGHT, TREBLE, G_MAJOR, true, "AABA", 60, "Andante allegretto",
        intArrayOf(0, 1, 2, 3, 4, 2, 1, 0), intArrayOf(4, 3, 2, 4, 5, 4, 2, 4), intArrayOf(2, 1, 0, 0), 0, 0,
        "Tema alegre en Sol Mayor con escalas ascendentes y fraseo popular clásico."
    ),
    RepertoireSpec(
        64, "ex_64", "Concierto para Trompa n.º 4 (K. 495)", "Rondó final · Allegretto", "W. A. Mozart",
        CLASSICAL, null, SIX_EIGHT, BASS, EB_MAJOR, true, "ABACA", 62, "Allegro vivace",
        intArrayOf(4, 0, 2, 4, 5, 4, 2, 0), intArrayOf(3, 4, 5, 4, 2, 1, 2, 4), intArrayOf(4, 2, 1, 0), 1, 0,
        "Famoso rondó de caza en Mi♭ Mayor (3♭), perfecto para bombardino y clarinete grave."
    ),
    RepertoireSpec(
        65, "ex_65", "Sinfonía n.º 101 «El Reloj» (Final 6/8)", "Adaptación temática", "J. Haydn",
        CLASSICAL, null, SIX_EIGHT, TREBLE, D_MAJOR, true, "AA'BB'A''CODA", 58, "Allegretto",
        intArrayOf(0, 2, 4, 3, 2, 4, 1, 0), intArrayOf(4, 5, 4, 3, 2, 1, 2, 4), intArrayOf(2, 1, 0, 0), 3, 1,
        "Estructura con variaciones y dosillos en 6/8 sobre el ingenio rítmico de Haydn."
    ),
    RepertoireSpec(
        66, "ex_66", "Barcarola de «Los Cuentos de Hoffmann»", "Belle nuit, ô nuit d'amour", "J. Offenbach",
        ROMANTIC, null, SIX_EIGHT, TREBLE, D_MAJOR, true, "ABA", 48, "Moderato",
        intArrayOf(2, 3, 2, 1, 2, 4, 3, 2), intArrayOf(4, 5, 4, 3, 2, 1, 2, 4), intArrayOf(2, 1, 0, 0), 1, 0,
        "Barcarola veneciana por excelencia en 6/8 con suave balanceo y puntillos."
    ),
    RepertoireSpec(
        67, "ex_67", "Barcarola Veneciana (Op. 19 n.º 6)", "Canciones sin palabras", "F. Mendelssohn",
        ROMANTIC, null, SIX_EIGHT, BASS, G_MINOR, true, "ABA", 50, "Andante sostenuto",
        intArrayOf(4, 2, 0, 1, 2, 3, 4, 2), intArrayOf(2, 3, 4, 5, 4, 3, 2, 4), intArrayOf(2, 1, 0, 0), 5, 1,
        "Lirismo romántico en Sol menor (2♭) con dosillos expresivos en Clave de Fa."
    ),
    RepertoireSpec(
        68, "ex_68", "El Caballero Salvaje (Op. 68 n.º 8)", "Álbum para la juventud", "R. Schumann",
        ROMANTIC, null, SIX_EIGHT, BASS, A_MINOR, true, "ABA", 64, "Allegro energico",
        intArrayOf(4, 0, 2, 4, 2, 0, 1, 2), intArrayOf(2, 4, 5, 4, 3, 2, 1, 4), intArrayOf(2, 1, 0, 0), 2, 2,
        "Energía rítmica en 6/8 sobre arpegios menores y contratiempos."
    ),
    RepertoireSpec(
        69, "ex_69", "La Mañana (Peer Gynt, Op. 46)", "Suite n.º 1 · Transp. a D Mayor", "E. Grieg",
        ROMANTIC, null, SIX_EIGHT, TREBLE, D_MAJOR, false, "AA'BB'A''CODA", 52, "Allegretto pastorale",
        intArrayOf(4, 2, 1, 0, 1, 2, 4, 2), intArrayOf(5, 4, 2, 1, 2, 4, 5, 4), intArrayOf(4, 2, 1, 0), 0, 0,
        "Transportada de Mi Mayor (4♯) a Re Mayor (2♯) respetando el límite curricular."
    ),
    RepertoireSpec(
        70, "ex_70", "Canción de Solveig (Peer Gynt)", "Tema pastoral en 6/8", "E. Grieg",
        ROMANTIC, null, SIX_EIGHT, BASS, A_MINOR, true, "AABA", 50, "Andante",
        intArrayOf(0, 2, 4, 5, 4, 2, 1, 0), intArrayOf(3, 4, 5, 4, 2, 1, 2, 4), intArrayOf(2, 1, 0, 0), 3, 1,
        "Contraste modal nórdico en La menor para trabajar entonación y dosillos."
    ),
    RepertoireSpec(
        71, "ex_71", "Muñeira de Chantada (Adaptación)", "Cancionero Gallego", "Tradicional Español",
        TRADITIONAL, null, SIX_EIGHT, TREBLE, C_MAJOR, true, "ABACA", 64, "Allegro vivace",
        intArrayOf(0, 2, 4, 5, 4, 3, 2, 1), intArrayOf(4, 5, 4, 2, 3, 2, 1, 4), intArrayOf(4, 2, 1, 0), 2, 0,
        "Danza tradicional gallega en 6/8 con ritmo saltado y rondó folclórico."
    ),
    RepertoireSpec(
        72, "ex_72", "Canto de Siega de Tierra de Campos", "Cancionero de Palencia", "Tradicional de Palencia",
        TRADITIONAL, null, SIX_EIGHT, BASS, F_MAJOR, true, "ABA", 52, "Andante espressivo",
        intArrayOf(0, 1, 2, 4, 3, 2, 1, 0), intArrayOf(3, 4, 5, 4, 2, 1, 2, 4), intArrayOf(2, 1, 0, 0), 5, 1,
        "Melodía de faena agrícola de Palencia adaptada a 6/8 con dosillos y ligaduras."
    ),
    RepertoireSpec(
        73, "ex_73", "Nana de Sevilla (Arreglo en 6/8)", "Canciones populares españolas", "Tradicional Español",
        TRADITIONAL, null, SIX_EIGHT, BASS, C_MINOR, true, "AABA", 48, "Dolce",
        intArrayOf(4, 3, 2, 1, 0, 1, 2, 0), intArrayOf(2, 3, 4, 3, 2, 1, 2, 4), intArrayOf(2, 1, 0, 0), 1, 2,
        "Arrullo tradicional en Do menor (3♭) con sensible Si♮ y fraseo tierno."
    ),

    // ==================== 9/8 (17 ejercicios -> total 18 con ej. 10) ====================
    RepertoireSpec(
        74, "ex_74", "Coral «Jesús, alegría de los hombres» (9/8)", "Cantata BWV 147 · Compás original", "J. S. Bach",
        BAROQUE, null, NINE_EIGHT, TREBLE, G_MAJOR, true, "ABA", 56, "Moderato fluente",
        intArrayOf(0, 1, 2, 4, 3, 2, 1, 2), intArrayOf(4, 5, 4, 3, 2, 1, 2, 4), intArrayOf(2, 1, 0, 0), 0, 0,
        "Compás original de 9/8 de la cantata BWV 147, referencia esencial del ternario compuesto."
    ),
    RepertoireSpec(
        75, "ex_75", "Giga de la Partita n.º 4 (BWV 828)", "Adaptación 3.º EE en 9/8", "J. S. Bach",
        BAROQUE, null, NINE_EIGHT, BASS, D_MAJOR, true, "AABA", 58, "Allegretto",
        intArrayOf(0, 2, 4, 5, 4, 2, 3, 1), intArrayOf(4, 3, 2, 4, 5, 4, 2, 4), intArrayOf(2, 1, 0, 0), 1, 0,
        "Giga barroca en Re Mayor en Clave de Fa con corchea con puntillo y dosillos."
    ),
    RepertoireSpec(
        76, "ex_76", "Concierto de Brandeburgo n.º 3 (Tema 9/8)", "Adaptación pedagógica", "J. S. Bach",
        BAROQUE, null, NINE_EIGHT, TREBLE, G_MAJOR, true, "ABACA", 56, "Allegro moderato",
        intArrayOf(0, 2, 1, 0, 4, 2, 1, 0), intArrayOf(4, 5, 4, 2, 3, 4, 5, 4), intArrayOf(5, 4, 2, 0), 2, 1,
        "Motivo barroco brillante distribuido en tres pulsos compuestos por compás."
    ),
    RepertoireSpec(
        77, "ex_77", "Sarabanda Pastoral en 9/8", "Suite barroca en Fa Mayor", "G. F. Händel",
        BAROQUE, null, NINE_EIGHT, BASS, F_MAJOR, true, "ABA", 48, "Andante pastorale",
        intArrayOf(0, 2, 3, 4, 3, 2, 1, 0), intArrayOf(3, 4, 5, 4, 2, 1, 2, 4), intArrayOf(2, 1, 0, 0), 3, 0,
        "Movimiento pastoral de amplio aliento en Fa Mayor (1♭) para lectura grave."
    ),
    RepertoireSpec(
        78, "ex_78", "Andante Grazioso en 9/8 (Estilo K. 331)", "Variación en ternario compuesto", "W. A. Mozart",
        CLASSICAL, null, NINE_EIGHT, TREBLE, A_MAJOR, true, "AA'BB'A''CODA", 50, "Andante grazioso",
        intArrayOf(2, 3, 2, 4, 1, 2, 1, 3), intArrayOf(4, 5, 4, 3, 2, 1, 2, 4), intArrayOf(2, 1, 0, 0), 1, 0,
        "Tema mozartiano con 3 sostenidos ampliado al compás de 9/8 con dosillos."
    ),
    RepertoireSpec(
        79, "ex_79", "Serenata de Viento (K. 361 · Adagio 9/8)", "Gran Partita · Adaptación", "W. A. Mozart",
        CLASSICAL, null, NINE_EIGHT, BASS, BB_MAJOR, true, "ABA", 46, "Adagio cantabile",
        intArrayOf(0, 2, 4, 3, 2, 1, 2, 0), intArrayOf(3, 4, 5, 4, 2, 1, 2, 4), intArrayOf(2, 1, 0, 0), 2, 1,
        "Cantabile clásico en Si♭ Mayor (2♭) pensado para clarinete chalumeau o bombardino."
    ),
    RepertoireSpec(
        80, "ex_80", "Adagio de la Sonata «Patética» (En 9/8)", "Adaptación ternaria compuesta", "L. van Beethoven",
        CLASSICAL, null, NINE_EIGHT, TREBLE, EB_MAJOR, false, "ABACA", 46, "Adagio cantabile",
        intArrayOf(2, 1, 2, 4, 3, 2, 1, 0), intArrayOf(4, 5, 4, 2, 3, 4, 5, 4), intArrayOf(2, 1, 0, 0), 4, 0,
        "Transportada de La♭ Mayor (4♭) a Mi♭ Mayor (3♭) para entonación ligada en 9/8."
    ),
    RepertoireSpec(
        81, "ex_81", "Pastoral Clásica en Do Mayor", "Trío con piano · Tema", "J. Haydn",
        CLASSICAL, null, NINE_EIGHT, BASS, C_MAJOR, true, "AABA", 54, "Andantino",
        intArrayOf(0, 2, 4, 2, 3, 2, 1, 0), intArrayOf(4, 3, 2, 1, 2, 4, 5, 4), intArrayOf(2, 1, 0, 0), 5, 0,
        "Elegancia haydniana en 9/8 con equilibrio entre corcheas y figuras con puntillo."
    ),
    RepertoireSpec(
        82, "ex_82", "Claro de Luna (Suite Bergamasque · 9/8)", "Tema principal · Transp. a Do M", "C. Debussy",
        ROMANTIC, null, NINE_EIGHT, TREBLE, C_MAJOR, false, "ABA", 44, "Andante très expressif",
        intArrayOf(4, 2, 1, 2, 0, 1, 2, 0), intArrayOf(4, 5, 4, 2, 3, 2, 1, 0), intArrayOf(2, 1, 0, 0), 2, 1,
        "Transportada de Re♭ Mayor (5♭) a Do Mayor (0 alt.) respetando el célebre 9/8 con dosillos."
    ),
    RepertoireSpec(
        83, "ex_83", "Nocturno en Mi♭ (Op. 9 n.º 2 · En 9/8)", "Adaptación 3.º EE", "F. Chopin",
        ROMANTIC, null, NINE_EIGHT, TREBLE, EB_MAJOR, true, "AA'BB'A''CODA", 46, "Andante",
        intArrayOf(4, 2, 3, 4, 5, 4, 2, 1), intArrayOf(3, 4, 5, 4, 2, 1, 2, 4), intArrayOf(2, 1, 0, 0), 1, 0,
        "Melodía nocturna en Mi♭ Mayor (3♭) con ornamentos románticos y Coda."
    ),
    RepertoireSpec(
        84, "ex_84", "Sinfonía n.º 3 · Poco Allegretto (En 9/8)", "Adaptación lírica en Do menor", "J. Brahms",
        ROMANTIC, null, NINE_EIGHT, BASS, C_MINOR, true, "ABA", 48, "Poco allegretto",
        intArrayOf(4, 5, 4, 3, 2, 1, 0, 2), intArrayOf(2, 3, 4, 5, 4, 3, 2, 4), intArrayOf(2, 1, 0, 0), 3, 2,
        "Tema romántico de violonchelo en Do menor (3♭) con intensa expresividad."
    ),
    RepertoireSpec(
        85, "ex_85", "Barcarola de Junio (Las Estaciones)", "Op. 37a n.º 6 · Adaptación 9/8", "P. I. Tchaikovsky",
        ROMANTIC, null, NINE_EIGHT, BASS, G_MINOR, true, "AABA", 48, "Andante cantabile",
        intArrayOf(0, 2, 4, 3, 2, 1, 0, 4), intArrayOf(3, 4, 5, 4, 2, 1, 2, 4), intArrayOf(2, 1, 0, 0), 4, 1,
        "Barcarola rusa en Sol menor (2♭) con balanceo pausado en Clave de Fa."
    ),
    RepertoireSpec(
        86, "ex_86", "Ensoñación (Träumerei · En 9/8)", "Escenas de niños, Op. 15", "R. Schumann",
        ROMANTIC, null, NINE_EIGHT, TREBLE, F_MAJOR, true, "ABA", 46, "Dolce espressivo",
        intArrayOf(0, 3, 2, 3, 4, 5, 4, 2), intArrayOf(4, 5, 4, 3, 2, 1, 2, 4), intArrayOf(2, 1, 0, 0), 5, 0,
        "Arco melódico romántico en Fa Mayor (1♭) con ligaduras y dosillos suaves."
    ),
    RepertoireSpec(
        87, "ex_87", "Alalá de la Montaña", "Canto tradicional del noroeste", "Tradicional Español",
        TRADITIONAL, null, NINE_EIGHT, TREBLE, D_MINOR, true, "ABA", 48, "Andante libre",
        intArrayOf(4, 3, 2, 1, 0, 1, 2, 0), intArrayOf(2, 3, 4, 5, 4, 3, 2, 4), intArrayOf(2, 1, 0, 0), 2, 2,
        "Canto tradicional melismático adaptado al pulso amplio de 9/8 en Re menor."
    ),
    RepertoireSpec(
        88, "ex_88", "Ronda del Carrión (Palencia)", "Cancionero de Tierra de Campos", "Tradicional de Palencia",
        TRADITIONAL, null, NINE_EIGHT, BASS, D_MAJOR, true, "ABACA", 52, "Moderato",
        intArrayOf(0, 2, 4, 3, 2, 1, 2, 0), intArrayOf(4, 5, 4, 2, 3, 4, 5, 4), intArrayOf(2, 1, 0, 0), 0, 0,
        "Ronda fluvial palentina en 9/8 que combina fluidez ternaria y dosillos."
    ),
    RepertoireSpec(
        89, "ex_89", "Canto de Boda Leonés", "Folclore de Castilla y León", "Tradicional de Castilla y León",
        TRADITIONAL, null, NINE_EIGHT, TREBLE, G_MAJOR, true, "AABA", 50, "Andante festivo",
        intArrayOf(0, 1, 2, 4, 3, 2, 1, 0), intArrayOf(4, 3, 2, 4, 5, 4, 3, 2), intArrayOf(2, 1, 0, 0), 1, 0,
        "Canto ceremonial tradicional en Sol Mayor con ornamentación en 9/8."
    ),
    RepertoireSpec(
        90, "ex_90", "Tonada Asturiana Pastoral", "Cancionero Popular Español", "Tradicional Español",
        TRADITIONAL, null, NINE_EIGHT, BASS, E_MINOR, true, "AA'BB'A''CODA", 48, "Espressivo",
        intArrayOf(0, 2, 4, 5, 4, 3, 2, 0), intArrayOf(2, 4, 5, 4, 3, 2, 1, 4), intArrayOf(2, 1, 0, 0), 3, 1,
        "Tonada de amplio fraseo en Mi menor (1♯) en registro tenor-barítono."
    ),

    // ==================== 12/8 (18 ejercicios completos) ====================
    RepertoireSpec(
        91, "ex_91", "Sinfonía Pastoral del Mesías (HWV 56)", "Pifa · Compás original 12/8", "G. F. Händel",
        BAROQUE, null, TWELVE_EIGHT, TREBLE, C_MAJOR, true, "ABA", 52, "Larghetto e mezzo piano",
        intArrayOf(2, 3, 4, 2, 1, 0, 2, 4), intArrayOf(4, 5, 4, 3, 2, 1, 2, 4), intArrayOf(2, 1, 0, 0), 0, 0,
        "Célebre Pastoral barroca originalmente en 12/8; paradigma del compás cuaternario compuesto."
    ),
    RepertoireSpec(
        92, "ex_92", "Sinfonía del Oratorio de Navidad (BWV 248)", "Pastorale en 12/8", "J. S. Bach",
        BAROQUE, null, TWELVE_EIGHT, TREBLE, G_MAJOR, true, "AA'BB'A''CODA", 50, "Andante pastorale",
        intArrayOf(0, 2, 4, 5, 4, 2, 1, 0), intArrayOf(4, 3, 2, 1, 2, 4, 5, 4), intArrayOf(2, 1, 0, 0), 1, 0,
        "Obra maestra barroca en 12/8 con corcheas con puntillo y diálogo pastoral."
    ),
    RepertoireSpec(
        93, "ex_93", "Giga de la Suite para Violonchelo n.º 3", "BWV 1009 · Adaptación 12/8", "J. S. Bach",
        BAROQUE, null, TWELVE_EIGHT, BASS, C_MAJOR, true, "AABA", 60, "Allegro",
        intArrayOf(4, 2, 0, 1, 2, 4, 5, 4), intArrayOf(3, 4, 5, 4, 2, 1, 2, 4), intArrayOf(2, 1, 0, 0), 2, 0,
        "Escritura idiomática para violonchelo en 12/8 con dosillos y arpegios."
    ),
    RepertoireSpec(
        94, "ex_94", "Concierto Grosso de Navidad (Op. 6 n.º 8)", "Pastorale ad libitum (12/8)", "A. Corelli",
        BAROQUE, null, TWELVE_EIGHT, BASS, G_MAJOR, true, "ABA", 48, "Largo pastorale",
        intArrayOf(0, 2, 4, 2, 3, 2, 1, 0), intArrayOf(4, 5, 4, 3, 2, 1, 2, 4), intArrayOf(2, 1, 0, 0), 3, 1,
        "Pastorale italiana original en 12/8 con ligaduras expresivas en Clave de Fa."
    ),
    RepertoireSpec(
        95, "ex_95", "Siciliana en Re menor (Op. 3 n.º 11)", "L'Estro Armonico · 12/8", "A. Vivaldi",
        BAROQUE, null, TWELVE_EIGHT, TREBLE, D_MINOR, true, "AABA", 48, "Largo e spiccato",
        intArrayOf(4, 5, 4, 3, 2, 1, 0, 2), intArrayOf(2, 3, 4, 5, 4, 3, 2, 4), intArrayOf(2, 1, 0, 0), 1, 2,
        "Largo veneciano original en 12/8 con ritmo siciliano y sensible Do♯."
    ),
    RepertoireSpec(
        96, "ex_96", "Sinfonía n.º 6 «Pastoral» (Escena del arroyo)", "Op. 68 · 2.º mov. en 12/8", "L. van Beethoven",
        CLASSICAL, null, TWELVE_EIGHT, TREBLE, BB_MAJOR, true, "AA'BB'A''CODA", 50, "Andante molto mosso",
        intArrayOf(0, 2, 4, 3, 2, 1, 0, 2), intArrayOf(4, 5, 4, 2, 3, 4, 5, 4), intArrayOf(2, 1, 0, 0), 0, 0,
        "El arroyo beethoveniano en 12/8 original en Si♭ Mayor (2♭), con fluidez continua."
    ),
    RepertoireSpec(
        97, "ex_97", "Sonata «Claro de Luna» (Tema en 12/8)", "Op. 27 n.º 2 · Transp. a Do m", "L. van Beethoven",
        CLASSICAL, null, TWELVE_EIGHT, BASS, C_MINOR, false, "ABA", 44, "Adagio sostenuto",
        intArrayOf(4, 4, 4, 4, 5, 4, 3, 2), intArrayOf(2, 3, 4, 5, 4, 3, 2, 4), intArrayOf(2, 1, 0, 0), 1, 2,
        "Transportada de Do♯ menor (4♯) a Do menor (3♭) para respetar el límite de alteraciones."
    ),
    RepertoireSpec(
        98, "ex_98", "Concierto para Piano n.º 21 (Andante 12/8)", "K. 467 · Adaptación 12/8", "W. A. Mozart",
        CLASSICAL, null, TWELVE_EIGHT, TREBLE, F_MAJOR, true, "ABA", 46, "Andante",
        intArrayOf(0, 2, 4, 5, 4, 3, 2, 1), intArrayOf(4, 5, 6, 4, 3, 2, 1, 4), intArrayOf(2, 1, 0, 0), 2, 0,
        "Cantabile mozartiano sobre pulso de tresillos continuos convertidos a 12/8."
    ),
    RepertoireSpec(
        99, "ex_99", "Andante del Cuarteto «Alondra» (12/8)", "Op. 64 n.º 5 · Adaptación", "J. Haydn",
        CLASSICAL, null, TWELVE_EIGHT, BASS, D_MAJOR, true, "ABACA", 50, "Adagio cantabile",
        intArrayOf(0, 2, 4, 3, 2, 1, 2, 0), intArrayOf(4, 5, 4, 2, 3, 4, 5, 4), intArrayOf(2, 1, 0, 0), 4, 1,
        "Fraseo clásico en Re Mayor (2♯) con contratiempos y dosillos en 12/8."
    ),
    RepertoireSpec(
        100, "ex_100", "Ave Maria (D. 839 · En 12/8)", "Ellens dritter Gesang", "F. Schubert",
        ROMANTIC, null, TWELVE_EIGHT, TREBLE, BB_MAJOR, true, "AABA", 44, "Sehr langsam",
        intArrayOf(0, -1, 0, 2, 1, 0, 2, 4), intArrayOf(4, 5, 4, 3, 2, 1, 2, 4), intArrayOf(2, 1, 0, 0), 1, 0,
        "Melodía universal de Schubert en Si♭ Mayor (2♭) con amplio balanceo en 12/8."
    ),
    RepertoireSpec(
        101, "ex_101", "Nocturno en Mi♭ Mayor (Op. 9 n.º 2 · 12/8)", "Compás original 12/8", "F. Chopin",
        ROMANTIC, null, TWELVE_EIGHT, TREBLE, EB_MAJOR, true, "ABACA", 46, "Andante",
        intArrayOf(4, 2, 3, 4, 5, 4, 2, 1), intArrayOf(3, 4, 5, 4, 2, 1, 2, 4), intArrayOf(2, 1, 0, 0), 2, 1,
        "Compás original de 12/8 del célebre Nocturno en Mi♭ Mayor (3♭) con dosillos."
    ),
    RepertoireSpec(
        102, "ex_102", "Canción sin Palabras (Op. 30 n.º 3)", "Consolación en 12/8", "F. Mendelssohn",
        ROMANTIC, null, TWELVE_EIGHT, BASS, A_MAJOR, true, "ABA", 48, "Adagio non troppo",
        intArrayOf(2, 4, 3, 2, 1, 0, 1, 2), intArrayOf(4, 5, 4, 3, 2, 1, 2, 4), intArrayOf(2, 1, 0, 0), 5, 0,
        "Tonalidad cálida de La Mayor (3♯) en Clave de Fa con ligaduras expresivas."
    ),
    RepertoireSpec(
        103, "ex_103", "Intermezzo en La menor (Op. 118 n.º 2 · 12/8)", "Adaptación lírica", "J. Brahms",
        ROMANTIC, null, TWELVE_EIGHT, BASS, A_MINOR, true, "ABA", 46, "Andante teneramente",
        intArrayOf(2, 4, 3, 2, 1, 0, 2, 4), intArrayOf(4, 5, 4, 3, 2, 1, 2, 4), intArrayOf(2, 1, 0, 0), 3, 1,
        "Lirismo brahmsiano en La menor trabajando el fraseo amplio en 12/8."
    ),
    RepertoireSpec(
        104, "ex_104", "Lago de los Cisnes · Tema (Adaptación 12/8)", "Op. 20 · Escena", "P. I. Tchaikovsky",
        ROMANTIC, null, TWELVE_EIGHT, TREBLE, B_MINOR, true, "AABA", 48, "Moderato",
        intArrayOf(4, 0, 1, 2, 3, 4, 2, 4), intArrayOf(5, 4, 3, 2, 1, 2, 3, 4), intArrayOf(2, 1, 0, 0), 4, 2,
        "Tonalidad original de Si menor (2♯) con dramatismo romántico y sensible La♯."
    ),
    RepertoireSpec(
        105, "ex_105", "Canto de Arada de Palencia (12/8)", "Cancionero Popular de Palencia", "Tradicional de Palencia",
        TRADITIONAL, null, TWELVE_EIGHT, BASS, D_MINOR, true, "ABA", 46, "Andante pausado",
        intArrayOf(0, 2, 3, 4, 3, 2, 1, 0), intArrayOf(3, 4, 5, 4, 2, 1, 2, 4), intArrayOf(2, 1, 0, 0), 0, 2,
        "Canto de labranza castellano-palentino en Re menor (1♭) adaptado a 12/8."
    ),
    RepertoireSpec(
        106, "ex_106", "Entradilla Castellana en 12/8", "Folclore de Castilla y León", "Tradicional Castellano",
        TRADITIONAL, null, TWELVE_EIGHT, TREBLE, G_MAJOR, true, "ABACA", 54, "Moderato con garbo",
        intArrayOf(0, 2, 4, 5, 4, 3, 2, 1), intArrayOf(4, 5, 4, 2, 3, 2, 1, 4), intArrayOf(2, 1, 0, 0), 2, 0,
        "Danza de dulzaina en 12/8 que alterna balanceo compuesto con dosillos."
    ),
    RepertoireSpec(
        107, "ex_107", "Charrada Salmantina (Arreglo 12/8)", "Cancionero Popular de Salamanca", "Tradicional de Castilla y León",
        TRADITIONAL, null, TWELVE_EIGHT, BASS, F_MAJOR, true, "AA'BB'A''CODA", 54, "Allegretto",
        intArrayOf(0, 2, 3, 4, 5, 4, 2, 0), intArrayOf(4, 3, 2, 4, 5, 4, 2, 4), intArrayOf(2, 1, 0, 0), 1, 0,
        "Aire charro adaptado al cuaternario compuesto en Fa Mayor con Coda festiva."
    ),
    RepertoireSpec(
        108, "ex_108", "Villancico Pastoral de la Catedral de Palencia", "Tradición coral castellana", "Tradicional de Palencia",
        TRADITIONAL, ROMANTIC, TWELVE_EIGHT, BASS, FS_MINOR, true, "AA'BB'A''CODA", 48, "Andante pastorale",
        intArrayOf(0, 2, 4, 3, 2, 1, 0, 2), intArrayOf(2, 4, 5, 4, 3, 2, 1, 4), intArrayOf(2, 1, 0, 0), 5, 1,
        "Cierre del catálogo en Fa♯ menor (3♯) con compás pastoral de 12/8 y estructura completa."
    )
)
