package com.example.music

import com.example.music.Clef.BASS
import com.example.music.Clef.TREBLE
import com.example.music.KeySignature.*
import com.example.music.Meter.*
import com.example.music.Period.*

/**
 * Exercises 11 to 59 (49 curated real-repertoire works across Baroque, Classical,
 * Romantic, and Spanish Traditional styles — covering 2/4, 3/4, 4/4, and 6/8).
 */
internal fun repertoireSpecsPartA(): List<RepertoireSpec> = listOf(
    // ==================== 2/4 (15 ejercicios -> total 18 con ej. 2, 5, 8) ====================
    RepertoireSpec(
        11, "ex_11", "Musette en Re Mayor (BWV Anh. 126)", "Cuaderno de Anna Magdalena Bach", "J. S. Bach",
        BAROQUE, null, TWO_FOUR, TREBLE, D_MAJOR, true, "ABA", 98, "Allegro moderato",
        intArrayOf(0, 2, 4, 2, 5, 4, 2, 0), intArrayOf(4, 5, 6, 4, 5, 3, 2, 4), intArrayOf(0, 4, 2, 0), 0, 0,
        "Danza pastoral barroca con bajo pedal de musette y articulación ágil en 2/4."
    ),
    RepertoireSpec(
        12, "ex_12", "Gavota en Sol Mayor (BWV 816)", "Suite Francesa n.º 5", "J. S. Bach",
        BAROQUE, null, TWO_FOUR, BASS, G_MAJOR, true, "AABA", 96, "Allegro",
        intArrayOf(4, 2, 0, 1, 2, 4, 3, 2), intArrayOf(5, 4, 3, 2, 1, 2, 3, 4), intArrayOf(2, 1, 0, 0), 1, 1,
        "Gavota barroca en Clave de Fa con corchea con puntillo y fraseo simétrico."
    ),
    RepertoireSpec(
        13, "ex_13", "Marcha en Re Mayor (BWV Anh. 122)", "Cuaderno de Anna Magdalena Bach", "C. P. E. Bach",
        BAROQUE, null, TWO_FOUR, TREBLE, D_MAJOR, true, "ABA", 102, "Alla marcia",
        intArrayOf(0, 2, 4, 7, 5, 4, 3, 2), intArrayOf(4, 6, 4, 2, 3, 5, 4, 2), intArrayOf(4, 2, 0, 0), 2, 0,
        "Marcha marcial con arpegios de tónica y semicorcheas en el pulso fuerte."
    ),
    RepertoireSpec(
        14, "ex_14", "Rigaudon en Do Mayor", "Piezas de clave", "H. Purcell",
        BAROQUE, null, TWO_FOUR, BASS, C_MAJOR, true, "ABACA", 96, "Vivace",
        intArrayOf(0, 1, 2, 0, 2, 3, 4, 2), intArrayOf(4, 3, 2, 1, 2, 4, 5, 4), intArrayOf(5, 4, 2, 1, 0), 3, 2,
        "Danza binaria inglesa adaptada a 3.º EE con síncopas y contrastes en rondó."
    ),
    RepertoireSpec(
        15, "ex_15", "Marcha Turca (Sonata K. 331)", "Rondo Alla Turca", "W. A. Mozart",
        CLASSICAL, null, TWO_FOUR, TREBLE, A_MINOR, true, "ABACA", 104, "Allegretto",
        intArrayOf(1, 0, -1, 0, 2, 3, 2, 1), intArrayOf(4, 5, 4, 3, 2, 3, 4, 2), intArrayOf(0, 2, 4, 5, 4, 2), 2, 1,
        "Motivo en La menor con semicorcheas y sensible Sol♯ en Clave de Sol."
    ),
    RepertoireSpec(
        16, "ex_16", "Contradanza en Do Mayor (WoO 14)", "Doce contradanzas", "L. van Beethoven",
        CLASSICAL, null, TWO_FOUR, BASS, C_MAJOR, true, "AABA", 100, "Allegro con brio",
        intArrayOf(4, 2, 0, 2, 4, 5, 4, 2), intArrayOf(3, 2, 1, 0, 1, 2, 3, 4), intArrayOf(0, 2, 4, 0), 4, 0,
        "Danza clásica con tresillos alegres y claridad tonal en Clave de Fa en 4.ª."
    ),
    RepertoireSpec(
        17, "ex_17", "Sonatina en Do Mayor (Op. 36 n.º 1)", "1.er movimiento · Allegro", "M. Clementi",
        CLASSICAL, null, TWO_FOUR, TREBLE, C_MAJOR, true, "AA'BB'A''CODA", 98, "Spiritoso",
        intArrayOf(0, 4, 2, 0, 1, 2, 3, 2), intArrayOf(4, 3, 2, 1, 0, 2, 4, 2), intArrayOf(2, 1, 0, 4, 0), 0, 0,
        "Tema clásico con escalas diatónicas, variaciones en semicorcheas y coda cadencial."
    ),
    RepertoireSpec(
        18, "ex_18", "Marcha de los Soldaditos (Op. 68 n.º 2)", "Álbum para la juventud", "R. Schumann",
        ROMANTIC, null, TWO_FOUR, BASS, G_MAJOR, true, "ABA", 96, "Munter und straff",
        intArrayOf(0, 2, 4, 4, 5, 4, 2, 0), intArrayOf(2, 3, 4, 5, 4, 2, 1, 2), intArrayOf(0, 4, 2, 0), 1, 0,
        "Ritmo de marcha con corchea con puntillo + semicorchea en registro grave."
    ),
    RepertoireSpec(
        19, "ex_19", "Momento Musical n.º 3 (D. 780)", "Air Russe · Transportada", "F. Schubert",
        ROMANTIC, null, TWO_FOUR, TREBLE, A_MINOR, false, "ABACA", 92, "Allegro moderato",
        intArrayOf(0, 2, 3, 2, 4, 3, 2, 0), intArrayOf(2, 4, 5, 4, 3, 2, 1, 2), intArrayOf(5, 4, 3, 2, 0), 3, 1,
        "Transportada de Fa menor (4♭) a La menor (0 alt.) para respetar el límite de 3.º EE."
    ),
    RepertoireSpec(
        20, "ex_20", "Danza Húngara n.º 5 (Tema A)", "Adaptación en Sol menor", "J. Brahms",
        ROMANTIC, null, TWO_FOUR, BASS, G_MINOR, false, "ABA", 90, "Allegro",
        intArrayOf(0, 2, 4, 4, 5, 4, 3, 2), intArrayOf(4, 5, 6, 4, 3, 2, 1, 4), intArrayOf(2, 1, 0, 0), 5, 2,
        "Transportada a Sol menor (2♭). Combina síncopas expresivas y corchea con puntillo."
    ),
    RepertoireSpec(
        21, "ex_21", "Marcha del Cascanueces (Op. 71a)", "Suite del Cascanueces", "P. I. Tchaikovsky",
        ROMANTIC, null, TWO_FOUR, TREBLE, G_MAJOR, true, "AABA", 104, "Tempo di marcia viva",
        intArrayOf(4, 2, 4, 5, 4, 2, 0, 2), intArrayOf(3, 4, 5, 3, 2, 1, 2, 4), intArrayOf(4, 2, 0, 0), 4, 0,
        "Tema brillante con tresillos característicos de la marcha orquestal en Sol Mayor."
    ),
    RepertoireSpec(
        22, "ex_22", "Paloteo de Villamuriel de Cerrato", "Danzas tradicionales de Palencia", "Tradicional de Palencia",
        TRADITIONAL, null, TWO_FOUR, TREBLE, D_MAJOR, true, "AA'BB'A''CODA", 96, "Airoso",
        intArrayOf(0, 1, 2, 4, 3, 2, 1, 0), intArrayOf(4, 3, 2, 4, 5, 4, 3, 2), intArrayOf(2, 4, 2, 1, 0), 2, 0,
        "Danza de palos palentina de Tierra de Campos y El Cerrato con ritmo incisivo en 2/4."
    ),
    RepertoireSpec(
        23, "ex_23", "Pasacalles de Dulzaina Castellana", "Cancionero de Castilla y León", "Tradicional Castellano",
        TRADITIONAL, null, TWO_FOUR, BASS, F_MAJOR, true, "ABACA", 98, "Con alegría",
        intArrayOf(0, 2, 3, 4, 5, 4, 2, 0), intArrayOf(4, 5, 4, 2, 3, 2, 1, 4), intArrayOf(5, 4, 2, 1, 0), 1, 1,
        "Melodía de dulzaina adaptada a registro grave con contratiempos y tresillos."
    ),
    RepertoireSpec(
        24, "ex_24", "Los cuatro muleros", "Canciones populares españolas", "Tradicional Español",
        TRADITIONAL, null, TWO_FOUR, TREBLE, E_MINOR, true, "AABA", 94, "Vivo",
        intArrayOf(0, 2, 4, 3, 2, 1, 0, 2), intArrayOf(4, 5, 4, 3, 2, 3, 4, 2), intArrayOf(2, 1, 0, 0), 3, 2,
        "Popular melodía andaluza-castellana con síncopas y giro cadencial menor."
    ),
    RepertoireSpec(
        25, "ex_25", "Baile de la Rosca", "Folclore tradicional leonés y palentino", "Tradicional de Castilla y León",
        TRADITIONAL, null, TWO_FOUR, BASS, BB_MAJOR, true, "ABA", 92, "Moderato",
        intArrayOf(0, 1, 2, 3, 4, 2, 1, 0), intArrayOf(4, 3, 2, 4, 5, 4, 2, 4), intArrayOf(2, 1, 0, 0), 0, 0,
        "Danza procesional en Si♭ Mayor (2♭) para consolidar la lectura en Clave de Fa."
    ),

    // ==================== 3/4 (16 ejercicios -> total 18 con ej. 1, 7) ====================
    RepertoireSpec(
        26, "ex_26", "Minueto en Sol menor (BWV Anh. 115)", "Cuaderno de Anna Magdalena Bach", "C. Petzold / J. S. Bach",
        BAROQUE, null, THREE_FOUR, BASS, G_MINOR, true, "ABA", 100, "Moderato",
        intArrayOf(4, 5, 4, 3, 2, 1, 0, 2), intArrayOf(2, 3, 4, 5, 4, 3, 2, 4), intArrayOf(2, 1, 0, 0), 0, 1,
        "Compañero en modo menor del célebre Minueto BWV Anh. 114, con sensible Fa♯."
    ),
    RepertoireSpec(
        27, "ex_27", "Zarabanda en Re menor (HWV 437)", "Suite para clave en Re menor", "G. F. Händel",
        BAROQUE, null, THREE_FOUR, BASS, D_MINOR, true, "AA'BB'A''CODA", 72, "Largo sostenuto",
        intArrayOf(0, 2, 4, 3, 2, 1, 0, 4), intArrayOf(3, 5, 4, 2, 1, 2, 3, 4), intArrayOf(2, 1, 0, 0), 1, 2,
        "Zarabanda solemne con acentuación en el segundo tiempo y negras con puntillo."
    ),
    RepertoireSpec(
        28, "ex_28", "Polonesa en Sol menor (BWV Anh. 119)", "Cuaderno de Anna Magdalena Bach", "J. S. Bach",
        BAROQUE, null, THREE_FOUR, TREBLE, G_MINOR, true, "ABA", 94, "Alla polacca",
        intArrayOf(0, 2, 4, 5, 4, 3, 2, 0), intArrayOf(4, 3, 2, 1, 2, 4, 5, 4), intArrayOf(2, 1, 0, 0), 2, 0,
        "Polonesa barroca en 3/4 con figuras de semicorchea y corchea con puntillo."
    ),
    RepertoireSpec(
        29, "ex_29", "Largo de «El Invierno» (Op. 8 n.º 4)", "Las Cuatro Estaciones", "A. Vivaldi",
        BAROQUE, null, THREE_FOUR, TREBLE, EB_MAJOR, true, "AABA", 74, "Largo cantabile",
        intArrayOf(4, 5, 4, 2, 3, 2, 1, 0), intArrayOf(5, 6, 5, 4, 3, 4, 5, 4), intArrayOf(2, 1, 0, 0), 1, 0,
        "Cantabile veneciano en Mi♭ Mayor (3♭) con ligaduras y fraseo expresivo."
    ),
    RepertoireSpec(
        30, "ex_30", "Minueto en Fa Mayor (K. 2)", "Primeras obras para teclado", "W. A. Mozart",
        CLASSICAL, null, THREE_FOUR, TREBLE, F_MAJOR, true, "ABA", 104, "Menuetto",
        intArrayOf(0, 2, 4, 5, 4, 2, 1, 0), intArrayOf(4, 5, 4, 3, 2, 1, 2, 4), intArrayOf(2, 1, 0, 0), 3, 0,
        "Minueto juvenil de Mozart con síncopas ligeras y claridad armónica."
    ),
    RepertoireSpec(
        31, "ex_31", "Minueto del Quinteto en Mi Mayor", "Quinteto Op. 11 n.º 5 · Transportado", "L. Boccherini",
        CLASSICAL, null, THREE_FOUR, BASS, D_MAJOR, false, "ABACA", 96, "Con grazia",
        intArrayOf(2, 4, 5, 4, 2, 1, 2, 0), intArrayOf(4, 3, 2, 1, 0, 2, 3, 4), intArrayOf(5, 4, 2, 1, 0), 4, 1,
        "Transportado de Mi Mayor (4♯) a Re Mayor (2♯) para cumplir el máximo de 3 alteraciones."
    ),
    RepertoireSpec(
        32, "ex_32", "Minueto en Sol Mayor (WoO 10 n.º 2)", "Seis minuetos para piano", "L. van Beethoven",
        CLASSICAL, null, THREE_FOUR, BASS, G_MAJOR, true, "AABA", 100, "Moderato",
        intArrayOf(2, 3, 4, 2, 5, 4, 3, 2), intArrayOf(4, 2, 0, 2, 3, 4, 5, 4), intArrayOf(2, 1, 0, 0), 5, 0,
        "Elegante minueto beethoveniano con corcheas con puntillo y contratiempos."
    ),
    RepertoireSpec(
        33, "ex_33", "Andante de la Sonata K. 283 (Tema)", "Sonata en Sol Mayor", "W. A. Mozart",
        CLASSICAL, null, THREE_FOUR, TREBLE, C_MAJOR, true, "AA'BB'A''CODA", 78, "Andante",
        intArrayOf(0, 2, 4, 3, 2, 1, 0, 2), intArrayOf(4, 5, 4, 2, 3, 4, 5, 4), intArrayOf(3, 2, 1, 0), 2, 1,
        "Tema lírico clásico con variaciones ornamentales en semicorcheas y tresillos."
    ),
    RepertoireSpec(
        34, "ex_34", "Vals en La menor (Op. posth. B. 150)", "Vals póstumo", "F. Chopin",
        ROMANTIC, null, THREE_FOUR, TREBLE, A_MINOR, true, "ABACA", 102, "Allegretto",
        intArrayOf(4, 0, 1, 2, 5, 4, 3, 2), intArrayOf(2, 4, 5, 4, 3, 2, 1, 4), intArrayOf(0, 2, 4, 2, 0), 4, 1,
        "Vals romántico en La menor con giros melódicos expresivos y tresillos."
    ),
    RepertoireSpec(
        35, "ex_35", "Preludio en La Mayor (Op. 28 n.º 7)", "Veinticuatro Preludios", "F. Chopin",
        ROMANTIC, null, THREE_FOUR, BASS, A_MAJOR, true, "AABA", 76, "Andantino",
        intArrayOf(4, 2, 3, 1, 2, 4, 5, 4), intArrayOf(5, 4, 3, 2, 1, 2, 3, 4), intArrayOf(2, 1, 0, 0), 1, 0,
        "Melodía íntima con tres sostenidos en Clave de Fa y balanceo de mazurca-vals."
    ),
    RepertoireSpec(
        36, "ex_36", "Vals Noble en Do Mayor (D. 969)", "Valses Nobles", "F. Schubert",
        ROMANTIC, null, THREE_FOUR, BASS, C_MAJOR, true, "ABA", 108, "Grazioso",
        intArrayOf(0, 2, 4, 7, 5, 4, 2, 0), intArrayOf(3, 4, 5, 4, 2, 1, 2, 4), intArrayOf(2, 1, 0, 0), 3, 0,
        "Vals vienés luminoso con síncopas elegantes y arpegios de tónica."
    ),
    RepertoireSpec(
        37, "ex_37", "Vals de las Flores (Tema)", "El Cascanueces, Op. 71a", "P. I. Tchaikovsky",
        ROMANTIC, null, THREE_FOUR, TREBLE, D_MAJOR, true, "AA'BB'A''CODA", 112, "Tempo di valse",
        intArrayOf(2, 4, 5, 4, 3, 2, 1, 0), intArrayOf(4, 5, 6, 5, 4, 3, 2, 4), intArrayOf(4, 2, 1, 0), 0, 2,
        "Gran vals sinfónico adaptado a lectura vocal en Re Mayor con sección Coda."
    ),
    RepertoireSpec(
        38, "ex_38", "Vals en La♭ transp. a Sol Mayor (Op. 39)", "Dieciséis valses", "J. Brahms",
        ROMANTIC, null, THREE_FOUR, BASS, G_MAJOR, false, "ABA", 86, "Dolce",
        intArrayOf(2, 4, 2, 0, 1, 3, 2, 0), intArrayOf(4, 5, 4, 2, 3, 4, 5, 4), intArrayOf(2, 1, 0, 0), 1, 0,
        "Transportado de La♭ Mayor (4♭) a Sol Mayor (1♯) manteniendo su lirismo original."
    ),
    RepertoireSpec(
        39, "ex_39", "Jota Palentina de Tierra de Campos", "Cancionero Popular de Palencia", "Tradicional de Palencia",
        TRADITIONAL, null, THREE_FOUR, TREBLE, G_MAJOR, true, "ABACA", 114, "Allegro con brio",
        intArrayOf(4, 4, 5, 4, 3, 2, 1, 0), intArrayOf(2, 3, 4, 5, 4, 2, 1, 4), intArrayOf(5, 4, 3, 2, 0), 4, 0,
        "Jota castellana palentina en 3/4 con aire vivo, tresillos y cadencia auténtica."
    ),
    RepertoireSpec(
        40, "ex_40", "El Vito (Danza tradicional)", "Cancionero Popular Español", "Tradicional Español",
        TRADITIONAL, null, THREE_FOUR, BASS, E_MINOR, true, "ABACA", 108, "Allegro vivace",
        intArrayOf(0, 1, 2, 3, 2, 1, 0, 2), intArrayOf(4, 3, 2, 1, 2, 3, 4, 2), intArrayOf(3, 2, 1, 0), 2, 2,
        "Célebre danza tradicional en 3/4 con carácter modal-menor y semicorcheas ágiles."
    ),
    RepertoireSpec(
        41, "ex_41", "Ronda de la Montaña Palentina", "Cantos de ronda de Castilla y León", "Tradicional de Palencia",
        TRADITIONAL, null, THREE_FOUR, BASS, F_MAJOR, true, "ABA", 92, "Cantabile",
        intArrayOf(0, 2, 4, 3, 2, 1, 2, 0), intArrayOf(3, 4, 5, 4, 2, 1, 2, 4), intArrayOf(2, 1, 0, 0), 5, 1,
        "Canto tradicional de ronda de Cervera y Aguilar con fraseo amplio en Fa Mayor."
    ),

    // ==================== 4/4 (16 ejercicios -> total 18 con ej. 4, 6) ====================
    RepertoireSpec(
        42, "ex_42", "Canon en Re Mayor (Tema principal)", "Canon y Giga", "J. Pachelbel",
        BAROQUE, null, FOUR_FOUR, TREBLE, D_MAJOR, true, "AA'BB'A''CODA", 84, "Andante",
        intArrayOf(2, 1, 0, -1, -2, -3, -2, -1), intArrayOf(4, 3, 2, 1, 0, 1, 2, 4), intArrayOf(2, 1, 0, 0), 2, 1,
        "Melodía barroca escalonada con variaciones progresivas en semicorcheas."
    ),
    RepertoireSpec(
        43, "ex_43", "Aria de la Suite en Re (BWV 1068)", "Suite orquestal n.º 3", "J. S. Bach",
        BAROQUE, null, FOUR_FOUR, TREBLE, D_MAJOR, true, "ABA", 72, "Adagio cantabile",
        intArrayOf(2, 2, 3, 2, 1, 0, 2, 4), intArrayOf(4, 5, 4, 3, 2, 1, 2, 4), intArrayOf(2, 1, 0, 0), 3, 0,
        "Línea melódica sostenida con síncopas expresivas y ligaduras de prolongación."
    ),
    RepertoireSpec(
        44, "ex_44", "La Primavera · Allegro (Op. 8 n.º 1)", "Las Cuatro Estaciones · Transp.", "A. Vivaldi",
        BAROQUE, null, FOUR_FOUR, TREBLE, D_MAJOR, false, "ABACA", 104, "Allegro",
        intArrayOf(0, 2, 2, 2, 1, 0, 4, 4), intArrayOf(4, 3, 2, 1, 2, 3, 4, 2), intArrayOf(5, 4, 3, 2, 0), 1, 0,
        "Transportada de Mi Mayor (4♯) a Re Mayor (2♯) para ajustarse a 3.º EE."
    ),
    RepertoireSpec(
        45, "ex_45", "Música Acuática · Air (HWV 348)", "Suite en Fa Mayor", "G. F. Händel",
        BAROQUE, null, FOUR_FOUR, BASS, F_MAJOR, true, "AABA", 92, "Andante maestoso",
        intArrayOf(0, 2, 4, 2, 3, 4, 5, 4), intArrayOf(4, 3, 2, 1, 2, 3, 4, 2), intArrayOf(2, 1, 0, 0), 0, 0,
        "Aire regio en Fa Mayor (1♭) en Clave de Fa con negras con puntillo y síncopas."
    ),
    RepertoireSpec(
        46, "ex_46", "Coral «Jesús, alegría de los hombres»", "Cantata BWV 147 · Adaptación 4/4", "J. S. Bach",
        BAROQUE, null, FOUR_FOUR, TREBLE, G_MAJOR, true, "ABA", 86, "Moderato",
        intArrayOf(0, 1, 2, 4, 3, 2, 1, 0), intArrayOf(2, 3, 4, 5, 4, 3, 2, 4), intArrayOf(2, 1, 0, 0), 4, 0,
        "Adaptación en 4/4 integrando tresillos continuos sobre el cantus firmus coral."
    ),
    RepertoireSpec(
        47, "ex_47", "Pequeña Serenata Nocturna (K. 525)", "1.er movimiento · Allegro", "W. A. Mozart",
        CLASSICAL, null, FOUR_FOUR, TREBLE, G_MAJOR, true, "AABA", 110, "Allegro",
        intArrayOf(0, -3, 0, -3, 0, 2, 4, 4), intArrayOf(3, 2, 1, 0, 1, 2, 3, 4), intArrayOf(4, 2, 0, 0), 1, 0,
        "Arpegio clásico ascendente de tónica con contrastes rítmicos en 4/4."
    ),
    RepertoireSpec(
        48, "ex_48", "Ave Verum Corpus (K. 618)", "Motete en Re Mayor", "W. A. Mozart",
        CLASSICAL, null, FOUR_FOUR, BASS, D_MAJOR, true, "ABA", 72, "Adagio",
        intArrayOf(4, 2, 3, 4, 5, 4, 3, 2), intArrayOf(2, 3, 4, 5, 4, 3, 2, 4), intArrayOf(2, 1, 0, 0), 3, 1,
        "Polifonía cantabile ideal para el control de la afinación y la respiración en Clave de Fa."
    ),
    RepertoireSpec(
        49, "ex_49", "Himno del Emperador (Op. 76 n.º 3)", "Cuarteto de cuerda · Poco adagio", "J. Haydn",
        CLASSICAL, null, FOUR_FOUR, TREBLE, G_MAJOR, true, "AABA", 82, "Poco adagio cantabile",
        intArrayOf(0, 1, 2, 1, 3, 2, 1, 0), intArrayOf(4, 3, 2, 1, 2, 3, 4, 2), intArrayOf(2, 1, 0, 0), 1, 0,
        "Tema noble con negras con puntillo y frases equilibradas de 4 compases."
    ),
    RepertoireSpec(
        50, "ex_50", "Sinfonía n.º 40 en Sol menor (K. 550)", "1.er movimiento · Molto allegro", "W. A. Mozart",
        CLASSICAL, null, FOUR_FOUR, BASS, G_MINOR, true, "ABACA", 104, "Allegro",
        intArrayOf(5, 4, 4, 5, 4, 4, 2, 0), intArrayOf(4, 3, 2, 1, 2, 3, 4, 2), intArrayOf(2, 1, 0, 0), 5, 2,
        "Célebre motivo semitonal en Sol menor (2♭) adaptado a lectura rítmico-melódica."
    ),
    RepertoireSpec(
        51, "ex_51", "Largo de la Sinfonía del Nuevo Mundo", "Sinfonía n.º 9 · Transp. a Do M", "A. Dvořák",
        ROMANTIC, null, FOUR_FOUR, TREBLE, C_MAJOR, false, "ABA", 70, "Largo",
        intArrayOf(2, 4, 4, 2, 1, 0, 1, 2), intArrayOf(4, 5, 4, 2, 3, 2, 1, 0), intArrayOf(2, 1, 0, 0), 1, 0,
        "Transportado de Re♭ Mayor (5♭) a Do Mayor (0 alt.) conservando sus corcheas con puntillo."
    ),
    RepertoireSpec(
        52, "ex_52", "Melodía (Op. 68 n.º 1)", "Álbum para la juventud", "R. Schumann",
        ROMANTIC, null, FOUR_FOUR, TREBLE, C_MAJOR, true, "AABA", 88, "Moderato",
        intArrayOf(2, 1, 0, 1, 2, 3, 4, 2), intArrayOf(4, 5, 4, 3, 2, 1, 2, 4), intArrayOf(2, 1, 0, 0), 0, 0,
        "Fraseo romántico cantabile con equilibrio entre grados conjuntos y arpegios."
    ),
    RepertoireSpec(
        53, "ex_53", "La Trucha · Tema (D. 550)", "Quinteto «La Trucha» · Transp.", "F. Schubert",
        ROMANTIC, null, FOUR_FOUR, BASS, D_MAJOR, false, "AA'BB'A''CODA", 96, "Andantino",
        intArrayOf(0, 2, 4, 4, 2, 0, 1, 2), intArrayOf(4, 5, 4, 2, 3, 4, 5, 4), intArrayOf(2, 1, 0, 0), 2, 0,
        "Transportada a Re Mayor (2♯) con frescura rítmica de semicorcheas y puntillos."
    ),
    RepertoireSpec(
        54, "ex_54", "El Cisne (El Carnaval de los Animales)", "Melodía para violonchelo", "C. Saint-Saëns",
        ROMANTIC, null, FOUR_FOUR, BASS, G_MAJOR, true, "ABA", 68, "Andantino grazioso",
        intArrayOf(2, 1, 0, -1, -2, 0, 2, 4), intArrayOf(4, 5, 6, 4, 3, 2, 1, 4), intArrayOf(2, 1, 0, 0), 3, 1,
        "Célebre cantilena para violonchelo en Sol Mayor con ligaduras y fraseo legato."
    ),
    RepertoireSpec(
        55, "ex_55", "Coro de Peregrinos (Tannhäuser)", "Tema coral romántico", "R. Wagner",
        ROMANTIC, null, FOUR_FOUR, BASS, EB_MAJOR, true, "AABA", 76, "Andante maestoso",
        intArrayOf(0, 1, 2, 3, 4, 3, 2, 0), intArrayOf(3, 4, 5, 4, 2, 1, 2, 4), intArrayOf(2, 1, 0, 0), 4, 0,
        "Sonoridad grave de bombardino/fagot en Mi♭ Mayor (3♭) con tresillos solemnes."
    ),
    RepertoireSpec(
        56, "ex_56", "Tres hojitas, madre", "Cancionero Popular de Asturias y León", "Tradicional Español",
        TRADITIONAL, null, FOUR_FOUR, TREBLE, F_MAJOR, true, "ABACA", 88, "Andante con moto",
        intArrayOf(0, 2, 3, 4, 4, 3, 2, 1), intArrayOf(4, 5, 4, 2, 3, 2, 1, 4), intArrayOf(2, 1, 0, 0), 3, 0,
        "Canción tradicional del noroeste español con síncopas suaves y estructura rondó."
    ),
    RepertoireSpec(
        57, "ex_57", "Romance del Conde Olinos", "Romancero tradicional de Castilla", "Tradicional Castellano",
        TRADITIONAL, null, FOUR_FOUR, BASS, D_MINOR, true, "ABA", 84, "Andante narrativo",
        intArrayOf(0, 2, 3, 4, 3, 2, 1, 0), intArrayOf(3, 4, 5, 4, 2, 1, 2, 4), intArrayOf(2, 1, 0, 0), 5, 2,
        "Antiguo romance castellano en Re menor (1♭) con contratiempos y cadencia modal."
    ),

    // ==================== 6/8 (2 ejercicios aquí + 14 en Parte B -> total 18 con ej. 3, 9) ====================
    RepertoireSpec(
        58, "ex_58", "Giga en Sol Mayor (BWV 816)", "Suite Francesa n.º 5", "J. S. Bach",
        BAROQUE, null, SIX_EIGHT, TREBLE, G_MAJOR, true, "AABA", 64, "Allegro vivace",
        intArrayOf(0, 2, 4, 5, 4, 2, 1, 0), intArrayOf(4, 5, 6, 4, 3, 2, 1, 4), intArrayOf(2, 1, 0, 0), 0, 0,
        "Giga barroca de pulso ágil en 6/8 con corcheas ligadas y articulación viva."
    ),
    RepertoireSpec(
        59, "ex_59", "Siciliana en Mi menor (BWV 1031)", "Sonata para flauta", "J. S. Bach",
        BAROQUE, null, SIX_EIGHT, BASS, E_MINOR, false, "ABA", 50, "Andante siciliano",
        intArrayOf(0, 2, 4, 5, 4, 3, 2, 1), intArrayOf(2, 4, 5, 4, 3, 2, 1, 4), intArrayOf(2, 1, 0, 0), 1, 1,
        "Transportada de Sol menor a Mi menor (1♯) con ritmo siciliano y dosillos."
    )
)
