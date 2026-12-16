package com.example.data

import com.example.model.InorganicAnalysisResult
import com.example.model.LanguageMode
import com.example.model.OrganicAnalysisResult
import com.example.model.PhysicalAnalysisResult
import com.example.model.StructuredExplanation

data class BilingualPreset<T>(
    val id: String,
    val badgeTitle: String,
    val subtitle: String,
    val english: T,
    val hinglish: T
) {
    fun forMode(mode: LanguageMode): T = when (mode) {
        LanguageMode.ENGLISH -> english
        LanguageMode.HINGLISH_DEVANAGARI -> hinglish
    }
}

object ChemistryPresets {

    val organicPresets: List<BilingualPreset<OrganicAnalysisResult>> = listOf(
        BilingualPreset(
            id = "alc_koh",
            badgeTitle = "CH₃-CH₂-Br + alc. KOH",
            subtitle = "β-Elimination (E2)",
            english = OrganicAnalysisResult(
                majorProduct = "Ethene (CH₂=CH₂)",
                reactionType = "β-Elimination (Dehydrohalogenation / E2)",
                balancedEquation = "CH₃-CH₂-Br + KOH (alc., Δ) ➔ CH₂=CH₂ + KBr + H₂O",
                explanation = StructuredExplanation(
                    goldenTrick = "Remember Satish Sir's Rule: 'Alc. KOH = Alkene banao, Aq. KOH = Alcohol banao!' Alcoholic medium supplies strong base RO⁻ which prefers β-H abstraction.",
                    conceptAndLogic = "In alcoholic KOH, ethoxide ions (C₂H₅O⁻) act as a strong base and abstract a β-hydrogen anti-periplanar to the leaving Br⁻ group in a single concerted E2 step, forming a C=C double bond.",
                    examExample = "CBSE/NEET Classic: CH₃-CH(Br)-CH₂-CH₃ + alc. KOH ➔ But-2-ene (81%, Saytzeff major) + But-1-ene (19%). More substituted alkene wins!",
                    practiceQuestion = "What is the major product when 2-bromopentane is heated with alcoholic KOH?",
                    practiceAnswerHint = "Pent-2-ene (more substituted Saytzeff alkene)."
                )
            ),
            hinglish = OrganicAnalysisResult(
                majorProduct = "Ethene (CH₂=CH₂)",
                reactionType = "β-Elimination (Dehydrohalogenation / E2)",
                balancedEquation = "CH₃-CH₂-Br + KOH (alc., Δ) ➔ CH₂=CH₂ + KBr + H₂O",
                explanation = StructuredExplanation(
                    goldenTrick = "सतीश सर की Golden Trick: 'अल्कोहलीय KOH हमेशा विलोपन (Elimination) कराकर Alkene बनाता है, और जलीय (aq.) KOH हमेशा Substitution कराकर Alcohol बनाता है!'",
                    conceptAndLogic = "Alcoholic KOH में C₂H₅O⁻ एक strong base की तरह काम करता है। यह β-carbon से H⁺ निकालता है और उसी समय α-carbon से Br⁻ बाहर निकलता है (Single-step E2 mechanism), जिससे C=C double bond बनता है।",
                    examExample = "NEET/Board Example: 2-Bromobutane को alc. KOH के साथ गर्म करने पर Saytzeff rule के अनुसार ज़्यादा substituted Alkene यानी But-2-ene (81%) Major product बनता है।",
                    practiceQuestion = "2-Bromopentane की reaction alcoholic KOH (Δ) से कराने पर Major product क्या बनेगा?",
                    practiceAnswerHint = "Pent-2-ene (Saytzeff rule के अनुसार ज़्यादा stable alkene)।"
                )
            )
        ),
        BilingualPreset(
            id = "aldol",
            badgeTitle = "CH₃-CHO + dil. NaOH",
            subtitle = "Aldol Condensation",
            english = OrganicAnalysisResult(
                majorProduct = "But-2-enal (CH₃-CH=CH-CHO)",
                reactionType = "Aldol Addition followed by Condensation (Δ)",
                balancedEquation = "2 CH₃-CHO + dil. NaOH, Δ ➔ CH₃-CH(OH)-CH₂-CHO ➔ CH₃-CH=CH-CHO + H₂O",
                explanation = StructuredExplanation(
                    goldenTrick = "α-H check trick: Only aldehydes/ketones with at least one α-Hydrogen give Aldol! On heating (Δ), remove H₂O between α-C and β-OH to form α,β-unsaturated aldehyde.",
                    conceptAndLogic = "Base OH⁻ removes an acidic α-H from CH₃-CHO to form a resonance-stabilized enolate ion. This nucleophile attacks the carbonyl carbon of a second CH₃-CHO molecule forming 3-hydroxybutanal (Aldol), which dehydrates on warming.",
                    examExample = "NEET PYQ: Which does NOT undergo Aldol condensation? Answer: HCHO or C₆H₅CHO (zero α-H).",
                    practiceQuestion = "How many α-hydrogens are present in Propanone (CH₃-CO-CH₃) for Aldol reaction?",
                    practiceAnswerHint = "6 α-hydrogens (3 on each methyl group next to C=O)."
                )
            ),
            hinglish = OrganicAnalysisResult(
                majorProduct = "But-2-enal (CH₃-CH=CH-CHO)",
                reactionType = "Aldol Condensation (α-H Aldehyde)",
                balancedEquation = "2 CH₃-CHO + dil. NaOH, Δ ➔ CH₃-CH(OH)-CH₂-CHO ➔ CH₃-CH=CH-CHO + H₂O",
                explanation = StructuredExplanation(
                    goldenTrick = "सतीश सर की Golden Trick: 'जिस Carbonyl के पास α-Hydrogen होगा, वो dil. NaOH में Aldol देगा; जिसके पास α-H नहीं होगा, वो conc. NaOH में Cannizzaro देगा!'",
                    conceptAndLogic = "Dilute NaOH पहले CH₃-CHO से acidic α-H निकालकर Enolate ion बनाता है। यह Enolate दूसरे CH₃-CHO के Carbonyl carbon पर attack करके β-hydroxy aldehyde (Aldol) बनाता है, जो गर्म (Δ) करने पर H₂O छोड़कर α,β-unsaturated aldehyde (But-2-enal) देता है।",
                    examExample = "NEET/Board Example: HCHO और Benzaldehyde (C₆H₅CHO) में α-H नहीं होता, इसलिए ये Aldol reaction नहीं देते।",
                    practiceQuestion = "Propanal (CH₃-CH₂-CHO) में कितने α-Hydrogen मौजूद हैं?",
                    practiceAnswerHint = "2 α-Hydrogens (CHO से जुड़े -CH₂- group पर)।"
                )
            )
        ),
        BilingualPreset(
            id = "reimer_tiemann",
            badgeTitle = "Phenol + CHCl₃ + NaOH",
            subtitle = "Reimer-Tiemann Reaction",
            english = OrganicAnalysisResult(
                majorProduct = "Salicylaldehyde (2-Hydroxybenzaldehyde)",
                reactionType = "Electrophilic Aromatic Substitution via Dichlorocarbene (:CCl₂)",
                balancedEquation = "C₆H₅OH + CHCl₃ + 3 NaOH ➔ o-HO-C₆H₄-CHO + 3 NaCl + 2 H₂O",
                explanation = StructuredExplanation(
                    goldenTrick = "Remember the Electrophile: CHCl₃ + OH⁻ creates neutral ':CCl₂' (Dichlorocarbene)! With CCl₄ instead of CHCl₃, you get Salicylic acid (-COOH).",
                    conceptAndLogic = "Base deprotonates Phenol to Phenoxide (strongly activating) and reacts with CHCl₃ to generate neutral electrophile :CCl₂. It attacks predominantly at the ortho position (stabilized by intramolecular H-bonding in Salicylaldehyde).",
                    examExample = "Board/JEE Favorite: Identify the intermediate electrophile in Reimer-Tiemann reaction ➔ Dichlorocarbene (:CCl₂, sp² hybridized, 6 valence e⁻).",
                    practiceQuestion = "What major product forms when Phenol reacts with CCl₄ + aq. NaOH followed by H⁺?",
                    practiceAnswerHint = "Salicylic acid (2-Hydroxybenzoic acid)."
                )
            ),
            hinglish = OrganicAnalysisResult(
                majorProduct = "Salicylaldehyde (o-Hydroxybenzaldehyde)",
                reactionType = "Reimer-Tiemann Reaction (:CCl₂ Intermediate)",
                balancedEquation = "C₆H₅OH + CHCl₃ + 3 NaOH ➔ o-HO-C₆H₄-CHO + 3 NaCl + 2 H₂O",
                explanation = StructuredExplanation(
                    goldenTrick = "सतीश सर की Golden Trick: 'CHCl₃ लो तो Salicylaldehyde (-CHO) बनेगा, और CCl₄ लो तो Salicylic Acid (-COOH) बनेगा! दोनों में Electrophile neutral Carbene (:CCl₂) होता है।'",
                    conceptAndLogic = "Phenol, NaOH के साथ Phenoxide ion बनाता है जो ring को बहुत activate करता है। वहीं CHCl₃ और OH⁻ मिलकर Dichlorocarbene (:CCl₂) electrophile बनाते हैं, जो ortho position पर attack करके hydrolysis के बाद Salicylaldehyde देता है।",
                    examExample = "NEET PYQ: Reimer-Tiemann reaction का attacking electrophile कौन सा है? उत्तर: Neutral Dichlorocarbene (:CCl₂)।",
                    practiceQuestion = "Salicylaldehyde में ortho-product para-product से ज़्यादा stable क्यों होता है?",
                    practiceAnswerHint = "Intramolecular Hydrogen Bonding (-OH और -CHO के बीच) के कारण।"
                )
            )
        ),
        BilingualPreset(
            id = "hoffmann",
            badgeTitle = "R-CONH₂ + Br₂ + KOH",
            subtitle = "Hoffmann Bromamide",
            english = OrganicAnalysisResult(
                majorProduct = "Primary Amine with 1 less carbon (R-NH₂)",
                reactionType = "Hoffmann Bromamide Degradation",
                balancedEquation = "CH₃-CONH₂ + Br₂ + 4 KOH ➔ CH₃-NH₂ + K₂CO₃ + 2 KBr + 2 H₂O",
                explanation = StructuredExplanation(
                    goldenTrick = "Step-Down Trick: 'CO गायब करो, Carbon कम करो!' Whenever you need a 1° Amine with one fewer carbon than the amide, pick Br₂ + 4 KOH.",
                    conceptAndLogic = "The amide undergoes N-bromination followed by base-induced rearrangement (nitrene-like concerted migration of alkyl group R with retention of configuration) to an isocyanate (R-N=C=O), which hydrolyzes to R-NH₂ and carbonate.",
                    examExample = "CBSE Conversion: Convert Benzoic acid to Aniline ➔ NH₃/Δ (Benzamide) ➔ Br₂ + KOH (Aniline).",
                    practiceQuestion = "Propanamide (CH₃CH₂CONH₂) on reaction with Br₂ + 4 KOH gives which amine?",
                    practiceAnswerHint = "Ethanamine (CH₃CH₂NH₂)."
                )
            ),
            hinglish = OrganicAnalysisResult(
                majorProduct = "Primary Amine (1 कम Carbon वाला R-NH₂)",
                reactionType = "Hoffmann Bromamide Degradation",
                balancedEquation = "CH₃-CONH₂ + Br₂ + 4 KOH ➔ CH₃-NH₂ + K₂CO₃ + 2 KBr + 2 H₂O",
                explanation = StructuredExplanation(
                    goldenTrick = "सतीश सर की Golden Trick: 'Br₂ + KOH देखते ही Amide के बीच का C=O हटा दो! 1 Carbon कम वाला 1° Amine तुरंत तैयार!'",
                    conceptAndLogic = "इस reaction में alkyl group (R) अपने pair of electrons के साथ Nitrogen पर migrate करता है (Retention of configuration के साथ)। बीच में Isocyanate (R-N=C=O) बनता है जो KOH से hydrolyze होकर Primary Amine देता है।",
                    examExample = "Board Conversion: Benzamide (C₆H₅CONH₂) + Br₂ + 4 KOH ➔ Aniline (C₆H₅NH₂) + K₂CO₃ + 2 KBr + 2 H₂O।",
                    practiceQuestion = "Ethanamide (CH₃CONH₂) से Methanamine (CH₃NH₂) बनाने के लिए कौन सा reagent उपयोग करेंगे?",
                    practiceAnswerHint = "Br₂ + aq. KOH (Hoffmann Bromamide Degradation)।"
                )
            )
        ),
        BilingualPreset(
            id = "ozonolysis",
            badgeTitle = "CH₃-CH=CH₂ + O₃, Zn/H₂O",
            subtitle = "Reductive Ozonolysis",
            english = OrganicAnalysisResult(
                majorProduct = "Ethanal (CH₃-CHO) + Methanal (HCHO)",
                reactionType = "Reductive Ozonolysis of Alkene",
                balancedEquation = "CH₃-CH=CH₂ + O₃ ➔ (Ozonide) + Zn/H₂O ➔ CH₃-CHO + HCHO + ZnO",
                explanation = StructuredExplanation(
                    goldenTrick = "Scissor Trick: 'Double bond को कैंची से काटो, और दोनों टूटे सिरों पर =O जोड़ दो!' Instant products without drawing ozonide!",
                    conceptAndLogic = "Ozone adds across the C=C π-bond to form a molozonide that rearranges to an ozonide. Zinc dust with H₂O reduces the ozonide cleanly into aldehydes/ketones and prevents further oxidation to acids.",
                    examExample = "JEE/NEET Reverse Q: An alkene on reductive ozonolysis gives only Propanone (2 moles). Identify the alkene ➔ 2,3-Dimethylbut-2-ene.",
                    practiceQuestion = "What products are formed upon reductive ozonolysis of But-2-ene (CH₃-CH=CH-CH₃)?",
                    practiceAnswerHint = "2 moles of Ethanal (CH₃-CHO)."
                )
            ),
            hinglish = OrganicAnalysisResult(
                majorProduct = "Ethanal (CH₃-CHO) + Methanal (HCHO)",
                reactionType = "Reductive Ozonolysis",
                balancedEquation = "CH₃-CH=CH₂ + O₃ ➔ (Ozonide) + Zn/H₂O ➔ CH₃-CHO + HCHO + ZnO",
                explanation = StructuredExplanation(
                    goldenTrick = "सतीश सर की Scissor Trick: 'C=C double bond को बीच से काटो और दोनों कटे हुए Carbon पर एक-एक Oxygen (=O) चिपका दो!'",
                    conceptAndLogic = "O₃ पहले Alkene के π-bond से जुड़कर cyclic Ozonide बनाता है। फिर Zn + H₂O (Reductive hydrolysis) इसे तोड़कर Aldehyde या Ketone बनाता है; Zn, H₂O₂ को रोककर acid बनने से बचाता है।",
                    examExample = "NEET PYQ: Ethene के reductive ozonolysis से 2 moles Methanal (HCHO) बनते हैं।",
                    practiceQuestion = "2-Methylpropene ((CH₃)₂C=CH₂) के reductive ozonolysis से क्या-क्या बनेगा?",
                    practiceAnswerHint = "Propanone (CH₃-CO-CH₃) और Methanal (HCHO)।"
                )
            )
        )
    )

    val inorganicPresets: List<BilingualPreset<InorganicAnalysisResult>> = listOf(
        BilingualPreset(
            id = "fe_cn6",
            badgeTitle = "[Fe(CN)₆]³⁻",
            subtitle = "Strong Field Complex",
            english = InorganicAnalysisResult(
                species = "[Fe(CN)₆]³⁻",
                hybridization = "d²sp³ (Inner Orbital)",
                geometry = "Octahedral",
                bondAngle = "90°",
                magneticBehavior = "Paramagnetic",
                unpairedElectrons = 1,
                magneticMomentBm = "1.73 BM",
                explanation = StructuredExplanation(
                    goldenTrick = "CN⁻ is a Strong Field Ligand (Δ₀ > P): Force pairing of Fe³⁺ (3d⁵) into t₂g⁵ e_g⁰! Only 1 unpaired e⁻ remains ➔ μ = √(1×3) = 1.73 BM.",
                    conceptAndLogic = "In [Fe(CN)₆]³⁻, Fe is in +3 state (3d⁵). Because CN⁻ creates a large crystal field splitting, electrons pair up in the lower t₂g orbitals leaving two empty 3d orbitals for d²sp³ hybridization.",
                    examExample = "NEET Classic Comparison: [Fe(CN)₆]³⁻ has 1 unpaired e⁻ (1.73 BM), whereas [Fe(CN)₆]⁴⁻ has Fe²⁺ (3d⁶, t₂g⁶) with 0 unpaired e⁻ (Diamagnetic).",
                    practiceQuestion = "Why is [Fe(CN)₆]³⁻ weakly paramagnetic while [FeF₆]³⁻ is strongly paramagnetic?",
                    practiceAnswerHint = "CN⁻ pairs 3d⁵ leaving n = 1 (1.73 BM), whereas weak F⁻ leaves n = 5 (5.92 BM)."
                )
            ),
            hinglish = InorganicAnalysisResult(
                species = "[Fe(CN)₆]³⁻",
                hybridization = "d²sp³ (Inner Orbital Complex)",
                geometry = "Octahedral",
                bondAngle = "90°",
                magneticBehavior = "Paramagnetic",
                unpairedElectrons = 1,
                magneticMomentBm = "1.73 BM",
                explanation = StructuredExplanation(
                    goldenTrick = "सतीश सर की Golden Trick: 'CN⁻, CO और NH₃ Strong Field Ligands हैं — ये electrons की pairing कराकर अंदर वाले d-orbital खाली कराते हैं!' यहाँ Fe³⁺ (3d⁵) में pairing के बाद n = 1 बचता है।",
                    conceptAndLogic = "Fe³⁺ का configuration 3d⁵ है। CN⁻ strong field ligand (Δ₀ > P) होने के कारण 5 electrons को t₂g में pair करता है (t₂g⁵ e_g⁰)। दो 3d orbitals खाली मिलने से d²sp³ hybridization और Octahedral geometry बनती है।",
                    examExample = "Board/NEET Comparison: [Fe(CN)₆]³⁻ में n = 1 (μ = 1.73 BM, Paramagnetic), जबकि [Fe(CN)₆]⁴⁻ में Fe²⁺ (3d⁶) पूरी तरह paired होकर n = 0 (Diamagnetic) होता है।",
                    practiceQuestion = "Spin-only magnetic moment formula μ = √(n(n+2)) से n = 1 के लिए μ का मान क्या होगा?",
                    practiceAnswerHint = "√(1 × 3) = √3 ≈ 1.73 BM।"
                )
            )
        ),
        BilingualPreset(
            id = "ni_cn4",
            badgeTitle = "[Ni(CN)₄]²⁻",
            subtitle = "Square Planar (dsp²)",
            english = InorganicAnalysisResult(
                species = "[Ni(CN)₄]²⁻",
                hybridization = "dsp²",
                geometry = "Square Planar",
                bondAngle = "90°",
                magneticBehavior = "Diamagnetic",
                unpairedElectrons = 0,
                magneticMomentBm = "0.00 BM",
                explanation = StructuredExplanation(
                    goldenTrick = "4-Coordinate Ni²⁺ Mantra: '[Ni(CN)₄]²⁻ = dsp², Square Planar, Diamagnetic' vs '[NiCl₄]²⁻ = sp³, Tetrahedral, Paramagnetic (2.83 BM)'!",
                    conceptAndLogic = "Ni²⁺ has 3d⁸ configuration. Strong field CN⁻ ligands force the two unpaired electrons in 3d to pair up, vacating one 3d orbital. Hybridization is dsp² yielding a flat square planar shape.",
                    examExample = "CBSE 3-Marker: Explain why [Ni(CN)₄]²⁻ is diamagnetic while [NiCl₄]²⁻ is paramagnetic using VBT.",
                    practiceQuestion = "What is the hybridization and magnetic moment of [Ni(CO)₄]?",
                    practiceAnswerHint = "sp³ tetrahedral, Diamagnetic (n = 0, μ = 0 BM) because Ni(0) becomes 3d¹⁰."
                )
            ),
            hinglish = InorganicAnalysisResult(
                species = "[Ni(CN)₄]²⁻",
                hybridization = "dsp²",
                geometry = "Square Planar",
                bondAngle = "90°",
                magneticBehavior = "Diamagnetic",
                unpairedElectrons = 0,
                magneticMomentBm = "0.00 BM",
                explanation = StructuredExplanation(
                    goldenTrick = "सतीश सर की Golden Trick: 'CN⁻ के साथ Ni²⁺ हमेशा dsp² (Square Planar, Diamagnetic) बनाता है, जबकि Cl⁻ के साथ Ni²⁺ sp³ (Tetrahedral, 2.83 BM) बनाता है!'",
                    conceptAndLogic = "Ni²⁺ (3d⁸) में सामान्यतः 2 unpaired electrons होते हैं। Strong ligand CN⁻ इन दोनों को pair कर देता है, जिससे एक 3d orbital खाली हो जाता है और dsp² hybridization से Square Planar geometry मिलती है।",
                    examExample = "Board VVI Question: [Ni(CN)₄]²⁻ और [NiCl₄]²⁻ की geometry अलग क्यों है? क्योंकि CN⁻ strong ligand (pairing) है और Cl⁻ weak ligand (no pairing)।",
                    practiceQuestion = "[NiCl₄]²⁻ में unpaired electrons (n) और hybridization क्या होगा?",
                    practiceAnswerHint = "sp³ hybridization और n = 2 unpaired electrons (μ = 2.83 BM)।"
                )
            )
        ),
        BilingualPreset(
            id = "sf4",
            badgeTitle = "SF₄",
            subtitle = "VSEPR See-Saw",
            english = InorganicAnalysisResult(
                species = "SF₄",
                hybridization = "sp³d",
                geometry = "See-saw (Trigonal Bipyramidal e⁻ geometry)",
                bondAngle = "101.6° (eq) & 173° (ax)",
                magneticBehavior = "Diamagnetic",
                unpairedElectrons = 0,
                magneticMomentBm = "0.00 BM",
                explanation = StructuredExplanation(
                    goldenTrick = "Steric Number Formula: H = ½(V + M - C + A) = ½(6 + 4) = 5 ➔ sp³d! Lone pair ALWAYS occupies the equatorial position in TBP to minimize 90° repulsions.",
                    conceptAndLogic = "Sulfur has 6 valence electrons: 4 form σ-bonds with Fluorine and 1 lone pair remains (4 bp + 1 lp = 5). Placing the lone pair equatorially gives only two 90° lp-bp repulsions instead of three, bending axial F-S-F slightly below 180°.",
                    examExample = "NEET PYQ: In SF₄, axial bonds are slightly longer than equatorial bonds due to greater lp-bp and bp-bp repulsions.",
                    practiceQuestion = "Using the steric number trick, find the shape of BrF₅ (5 bp + 1 lp).",
                    practiceAnswerHint = "sp³d² hybridization, Square Pyramidal shape."
                )
            ),
            hinglish = InorganicAnalysisResult(
                species = "SF₄",
                hybridization = "sp³d",
                geometry = "See-saw (4 Bond Pair + 1 Lone Pair)",
                bondAngle = "~101.6° (equatorial) & ~173° (axial)",
                magneticBehavior = "Diamagnetic",
                unpairedElectrons = 0,
                magneticMomentBm = "0.00 BM",
                explanation = StructuredExplanation(
                    goldenTrick = "सतीश सर का Steric Formula: H = ½(V + M - C + A) = ½(6 + 4) = 5 (sp³d)! याद रखो: sp³d में Lone Pair हमेशा Equatorial position पर बैठता है!",
                    conceptAndLogic = "Sulfur के 6 valence electrons में से 4 Fluorine के साथ bond बनाते हैं और 1 Lone pair बचता है। Equatorial position पर Lone pair रखने से 90° repulsion कम होता है, जिससे See-saw shape बनता है।",
                    examExample = "JEE/NEET Concept: SF₄ में axial S-F bond, equatorial bond से थोड़े लंबे होते हैं।",
                    practiceQuestion = "ClF₃ (3 bp + 2 lp) का hybridization और shape क्या होगा?",
                    practiceAnswerHint = "sp³d hybridization, Bent T-shape।"
                )
            )
        ),
        BilingualPreset(
            id = "xef4",
            badgeTitle = "XeF₄",
            subtitle = "Square Planar (4 bp + 2 lp)",
            english = InorganicAnalysisResult(
                species = "XeF₄",
                hybridization = "sp³d²",
                geometry = "Square Planar (Octahedral e⁻ geometry)",
                bondAngle = "90°",
                magneticBehavior = "Diamagnetic",
                unpairedElectrons = 0,
                magneticMomentBm = "0.00 BM",
                explanation = StructuredExplanation(
                    goldenTrick = "Noble Gas Shortcut: Xe has 8 valence e⁻. 4 used by F ➔ 4 left = 2 lone pairs! 4 bp + 2 lp = 6 (sp³d²). Put 2 lone pairs opposite (180° apart) ➔ Square Planar!",
                    conceptAndLogic = "With 6 electron domains around Xenon, the electron geometry is Octahedral. Keeping the two bulky lone pairs trans (180° apart) cancels their repulsion and places the four Fluorines in one plane.",
                    examExample = "NCERT Favorite: Match XeF₂ (Linear), XeF₄ (Square Planar), and XeF₆ (Distorted Octahedral).",
                    practiceQuestion = "How many lone pairs are present on Xenon in XeOF₄?",
                    practiceAnswerHint = "1 lone pair (4 F + 1 double-bonded O use 6 e⁻ out of 8 ➔ 1 lp, Square Pyramidal)."
                )
            ),
            hinglish = InorganicAnalysisResult(
                species = "XeF₄",
                hybridization = "sp³d²",
                geometry = "Square Planar (4 bp + 2 lp)",
                bondAngle = "90°",
                magneticBehavior = "Diamagnetic",
                unpairedElectrons = 0,
                magneticMomentBm = "0.00 BM",
                explanation = StructuredExplanation(
                    goldenTrick = "सतीश सर की Noble Gas Trick: 'Xe के 8 electrons में से 4 F ले गए, बचे 4 यानी 2 Lone Pairs!' 4 bp + 2 lp = 6 (sp³d²) — दोनों Lone pairs को 180° (opposite) रखो, shape Square Planar मिलेगा!",
                    conceptAndLogic = "6 electron pairs के लिए base geometry Octahedral होती है। दोनों lone pairs को ऊपर-नीचे (trans position) रखने से lone pair–lone pair repulsion minimum हो जाता है और चारों F एक ही plane में आ जाते हैं।",
                    examExample = "NEET VVI Table: XeF₂ (Linear, 3 lp), XeF₄ (Square Planar, 2 lp), XeF₆ (Distorted Octahedral, 1 lp)।",
                    practiceQuestion = "XeF₂ में Xenon पर कितने Lone pairs होते हैं?",
                    practiceAnswerHint = "3 Lone pairs (sp³d hybridization, Linear shape)।"
                )
            )
        )
    )

    val physicalPresets: List<BilingualPreset<PhysicalAnalysisResult>> = listOf(
        BilingualPreset(
            id = "first_order_75",
            badgeTitle = "First-Order t₇₅% vs t₅₀%",
            subtitle = "Chemical Kinetics",
            english = PhysicalAnalysisResult(
                topic = "First-Order Chemical Kinetics",
                formulaUsed = "k = (2.303 / t) × log₁₀([R]₀ / [R]ₜ)  &  t₁/₂ = 0.693 / k",
                stepByStepSolution = listOf(
                    "Step 1: Let initial concentration [R]₀ = 100.",
                    "Step 2: For 75% completion, remaining [R]ₜ = 100 - 75 = 25.",
                    "Step 3: t₇₅% = (2.303 / k) × log₁₀(100 / 25) = (2.303 / k) × log₁₀(4).",
                    "Step 4: Since log₁₀(4) = 2 × log₁₀(2), t₇₅% = 2 × [(2.303 / k) × log₁₀(2)] = 2 × t₅₀%."
                ),
                finalResult = "t₇₅% = 2 × t₅₀% (Exact 2 half-lives)",
                explanation = StructuredExplanation(
                    goldenTrick = "Satish Sir's Half-Life Ladder: 50% = 1 t₁/₂, 75% = 2 t₁/₂, 87.5% = 3 t₁/₂, 99.9% ≈ 10 t₁/₂! No log table needed for NEET/JEE!",
                    conceptAndLogic = "In a first-order reaction, half-life (t₁/₂ = 0.693/k) is completely independent of initial concentration. Every equal interval of t₁/₂ halves whatever reactant remains.",
                    examExample = "CBSE 2024 Pattern: If t₁/₂ of a first-order reaction is 20 min, find the time required for 75% completion ➔ 2 × 20 = 40 min.",
                    practiceQuestion = "If a first-order reaction takes 15 minutes for 50% completion, how long will it take for 87.5% completion?",
                    practiceAnswerHint = "3 × 15 = 45 minutes (since 100 ➔ 50 ➔ 25 ➔ 12.5 takes 3 half-lives)."
                )
            ),
            hinglish = PhysicalAnalysisResult(
                topic = "First-Order Chemical Kinetics",
                formulaUsed = "k = (2.303 / t) × log₁₀([R]₀ / [R]ₜ)  और  t₁/₂ = 0.693 / k",
                stepByStepSolution = listOf(
                    "Step 1: मान लो प्रारंभिक मात्रा [R]₀ = 100 है।",
                    "Step 2: 75% reaction पूरा होने पर बचा हुआ reactant [R]ₜ = 100 - 75 = 25।",
                    "Step 3: t₇₅% = (2.303 / k) × log₁₀(100 / 25) = (2.303 / k) × log₁₀(4)।",
                    "Step 4: क्योंकि log₁₀(4) = 2 × log₁₀(2), इसलिए t₇₅% = 2 × t₅₀%।"
                ),
                finalResult = "t₇₅% = 2 × t₅₀% (ठीक 2 Half-Lives)",
                explanation = StructuredExplanation(
                    goldenTrick = "सतीश सर की Half-Life Ladder Trick: '50% = 1 t₁/₂, 75% = 2 t₁/₂, 87.5% = 3 t₁/₂, और 99.9% ≈ 10 t₁/₂!' बिना log table के सेकंडों में answer आएगा!",
                    conceptAndLogic = "First-order reaction का t₁/₂ प्रारंभिक concentration पर निर्भर नहीं करता। हर एक half-life में बची हुई मात्रा आधी हो जाती है (100% ➔ 50% ➔ 25% ➔ 12.5%)।",
                    examExample = "Board/NEET Example: यदि किसी first-order reaction का t₅₀% = 30 min है, तो 75% पूरा होने में 2 × 30 = 60 min लगेंगे।",
                    practiceQuestion = "यदि t₁/₂ = 10 min है, तो 99.9% reaction पूरा होने में लगभग कितना समय लगेगा?",
                    practiceAnswerHint = "10 × 10 = 100 minutes (t₉₉.₉% ≈ 10 × t₅₀%)।"
                )
            )
        ),
        BilingualPreset(
            id = "molarity_naoh",
            badgeTitle = "4 g NaOH in 250 mL",
            subtitle = "Solutions • Molarity",
            english = PhysicalAnalysisResult(
                topic = "Molarity of Solution",
                formulaUsed = "M = (w × 1000) / (M_solute × V_mL)",
                stepByStepSolution = listOf(
                    "Step 1: Given mass of NaOH (w) = 4 g, Volume (V) = 250 mL.",
                    "Step 2: Molar mass of NaOH = 23 + 16 + 1 = 40 g/mol.",
                    "Step 3: Moles of NaOH = 4 / 40 = 0.1 mol.",
                    "Step 4: Molarity (M) = (0.1 × 1000) / 250 = 0.4 M (mol L⁻¹)."
                ),
                finalResult = "0.4 M (mol/L)",
                explanation = StructuredExplanation(
                    goldenTrick = "Temperature Trap Alert: Molarity depends on Volume (V), so Molarity CHANGES with temperature! Molality (m) depends on mass of solvent, so Molality is temperature-INDEPENDENT.",
                    conceptAndLogic = "Molarity measures moles of solute dissolved per liter (1000 mL) of solution. Always convert volume from mL to L by multiplying numerator by 1000.",
                    examExample = "CBSE Board 1-Marker: Why is Molality preferred over Molarity in expressing concentration? Because Molality is independent of temperature.",
                    practiceQuestion = "Find the molarity of 9.8 g H₂SO₄ (M = 98 g/mol) dissolved in 500 mL of solution.",
                    practiceAnswerHint = "(9.8 × 1000) / (98 × 500) = 0.2 M."
                )
            ),
            hinglish = PhysicalAnalysisResult(
                topic = "Molarity (मोलरता) Numerical",
                formulaUsed = "M = (w × 1000) / (M_solute × V_mL)",
                stepByStepSolution = listOf(
                    "Step 1: दिया गया mass (w) = 4 g NaOH, Volume (V) = 250 mL।",
                    "Step 2: NaOH का Molar mass = 23 + 16 + 1 = 40 g/mol।",
                    "Step 3: NaOH के moles = 4 / 40 = 0.1 mol।",
                    "Step 4: Molarity M = (0.1 × 1000) / 250 = 0.4 M (mol/L)।"
                ),
                finalResult = "0.4 M (mol L⁻¹)",
                explanation = StructuredExplanation(
                    goldenTrick = "सतीश सर की Temperature Trap Trick: 'जिसमें Volume (L या mL) आएगा वो Temperature से बदलेगा (Molarity); जिसमें सिर्फ Mass आएगा वो Temperature से नहीं बदलेगा (Molality, Mole Fraction)!'",
                    conceptAndLogic = "1 Litre (1000 mL) solution में घुले हुए solute के moles की संख्या को Molarity कहते हैं। Volume mL में हो तो हमेशा ऊपर 1000 से multiply करें।",
                    examExample = "Board VVI Q: Concentration के लिए Molality को Molarity से बेहतर क्यों माना जाता है? उत्तर: क्योंकि Molality temperature से independent होती है।",
                    practiceQuestion = "4.9 g H₂SO₄ (M = 98) को 250 mL solution में घोलने पर Molarity कितनी होगी?",
                    practiceAnswerHint = "(4.9 × 1000) / (98 × 250) = 0.2 M।"
                )
            )
        ),
        BilingualPreset(
            id = "ph_hcl_dilution",
            badgeTitle = "pH of 10⁻⁸ M HCl",
            subtitle = "Ionic Equilibrium Trap",
            english = PhysicalAnalysisResult(
                topic = "Ionic Equilibrium • Extreme Dilution pH",
                formulaUsed = "[H⁺]_total = [H⁺]_acid + [H⁺]_water  &  [H⁺][OH⁻] = 10⁻¹⁴ (298 K)",
                stepByStepSolution = listOf(
                    "Step 1: Acid cannot have pH > 7! Ignore the trap of writing pH = 8.",
                    "Step 2: Water auto-ionization gives [H⁺] = 10⁻⁷ M, comparable to 10⁻⁸ M HCl.",
                    "Step 3: Let x = [OH⁻] from water ➔ [H⁺]_total = 10⁻⁸ + x.",
                    "Step 4: (10⁻⁸ + x)x = 10⁻¹⁴ ➔ x ≈ 0.95 × 10⁻⁷ ➔ [H⁺]_total ≈ 1.05 × 10⁻⁷ M.",
                    "Step 5: pH = -log₁₀(1.05 × 10⁻⁷) = 7 - log₁₀(1.05) ≈ 6.98."
                ),
                finalResult = "pH ≈ 6.98 (Slightly acidic, < 7)",
                explanation = StructuredExplanation(
                    goldenTrick = "Acid pH Boundary Trick: 'An acid in water at 25°C can NEVER have pH > 7!' For 10⁻⁸ M strong acid, the answer is always just under 7 (~6.98)!",
                    conceptAndLogic = "When acid concentration drops to ≤ 10⁻⁶ M, water's contribution ([H⁺] = 10⁻⁷ M at 298 K) cannot be neglected. Charge balance [H⁺] = [Cl⁻] + [OH⁻] guarantees pH stays < 7.",
                    examExample = "NEET/JEE Favorite: pH of 10⁻⁸ M HCl at 298 K is (A) 8 (B) 6 (C) 6.98 (D) 7.02 ➔ Answer: (C) 6.98!",
                    practiceQuestion = "What is the approximate pH of a 10⁻⁸ M NaOH solution at 298 K?",
                    practiceAnswerHint = "Slightly basic, ~7.02 (since pOH ≈ 6.98 ➔ pH = 14 - 6.98 = 7.02)."
                )
            ),
            hinglish = PhysicalAnalysisResult(
                topic = "Ionic Equilibrium • pH Dilution Trap",
                formulaUsed = "[H⁺]_total = [H⁺]_acid + [H⁺]_water  और  Kw = [H⁺][OH⁻] = 10⁻¹⁴",
                stepByStepSolution = listOf(
                    "Step 1: सीधा pH = 8 मत लिखना! Acid का pH कभी 7 से ज़्यादा (basic) नहीं हो सकता।",
                    "Step 2: 298 K पर पानी से मिलने वाला [H⁺] = 10⁻⁷ M, HCl (10⁻⁸ M) से बड़ा है।",
                    "Step 3: [H⁺]_total = 10⁻⁸ + x (जहाँ x = [OH⁻] water से), और (10⁻⁸ + x)x = 10⁻¹⁴।",
                    "Step 4: हल करने पर [H⁺]_total ≈ 1.05 × 10⁻⁷ M मिलता है।",
                    "Step 5: pH = -log₁₀(1.05 × 10⁻⁷) ≈ 6.98।"
                ),
                finalResult = "pH ≈ 6.98 (7 से थोड़ा कम, Acidic)",
                explanation = StructuredExplanation(
                    goldenTrick = "सतीश सर की Golden Trick: 'Acid को कितना भी dilute कर दो, 25°C पर उसका pH 7 से ज़्यादा नहीं होगा! 10⁻⁸ M HCl का pH हमेशा 6.98 (7 के ठीक नीचे) टिकता है!'",
                    conceptAndLogic = "जब acid की concentration 10⁻⁶ M से कम होती है, तो पानी के auto-ionization (10⁻⁷ M H⁺) को जोड़ना ज़रूरी होता है।",
                    examExample = "NEET/JEE Super Trap: 10⁻⁸ M HCl का pH क्या है? 8 नहीं, बल्कि 6.98!",
                    practiceQuestion = "इसी तरह 10⁻⁸ M NaOH (Base) का pH 298 K पर लगभग कितना होगा?",
                    practiceAnswerHint = "7.02 (7 से थोड़ा ज़्यादा, क्योंकि Base का pH < 7 नहीं हो सकता)।"
                )
            )
        )
    )
}
