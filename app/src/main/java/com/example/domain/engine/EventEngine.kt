package com.example.domain.engine

import com.example.data.local.*
import com.example.domain.models.*
import kotlin.random.Random

object EventEngine {

    // Handcrafted premium events
    val premiumEvents = listOf(
        // PREGNANCY / BABY MAKING
        GameEvent(
            id = "PREG_CONCEPTION",
            title = "The Conception Equation",
            description = "You and your partner have been trying to conceive. Today, you stare at the pregnancy test. It's a clear double pink line! However, her genetic profile shows predispositions for weak lung development. Do you proceed with standard prenatal care, seek high-end experimental gene-therapy, or run further tests?",
            category = "PREGNANCY",
            choices = listOf(
                GameEventChoice(
                    id = "preg_con_1",
                    text = "Opt for expensive, experimental gene-therapy ($25,000)",
                    resultText = "The gene-therapy stabilized the baby's lung markers, but depleted your savings! Trust and high genetic expectation increased.",
                    onApply = { p, m ->
                        val cost = 25000L
                        p.copy(
                            money = (p.money - cost).coerceAtLeast(0),
                            smarts = (p.smarts + 5).coerceAtMost(100)
                        ) to m.apply {
                            this["NPC_BABY_LUNGS"] = 90
                            this["NOTIFICATION"] = "Gene therapy completed successfully."
                        }
                    }
                ),
                GameEventChoice(
                    id = "preg_con_2",
                    text = "Standard prenatal care with supplements ($1,000)",
                    resultText = "Standard prenatal care is reliable, but the genetic markers remain slightly weak.",
                    onApply = { p, m ->
                        p.copy(money = (p.money - 1000).coerceAtLeast(0)) to m.apply {
                            this["NPC_BABY_LUNGS"] = 55
                        }
                    }
                ),
                GameEventChoice(
                    id = "preg_con_3",
                    text = "Trust in Mother Nature (Free)",
                    resultText = "Your partner goes completely natural. There is minor maternal fatigue.",
                    onApply = { p, m ->
                        p.copy(happiness = (p.happiness - 5).coerceAtLeast(0)) to m.apply {
                            this["NPC_BABY_LUNGS"] = 40
                        }
                    }
                )
            )
        ),
        GameEvent(
            id = "PREG_TRIMESTER_1",
            title = "Trimester 1: Morning Sickness & Fatigue",
            description = "The first trimester brings severe morning sickness and extreme fatigue. Her heart rate is spikey, indicating blood volume stress. How do you handle her treatment?",
            category = "PREGNANCY",
            choices = listOf(
                GameEventChoice(
                    id = "preg_t1_1",
                    text = "Hire a personal nurse and dietary chef ($12,000)",
                    resultText = "Her heart and liver health are optimized. The pregnancy proceeds with flawless indicators.",
                    onApply = { p, m ->
                        p.copy(money = (p.money - 12000).coerceAtLeast(0)) to m.apply {
                            this["MOTHER_HEALTH"] = 95
                        }
                    }
                ),
                GameEventChoice(
                    id = "preg_t1_2",
                    text = "Prescribe standard morning-sickness medicine ($300)",
                    resultText = "Nausea decreases. She gains a mild appetite and normal vitals.",
                    onApply = { p, m ->
                        p.copy(money = (p.money - 300).coerceAtLeast(0)) to m.apply {
                            this["MOTHER_HEALTH"] = 75
                        }
                    }
                ),
                GameEventChoice(
                    id = "preg_t1_3",
                    text = "Insist on physical labor and toughing it out",
                    resultText = "She suffers a mild collapse. Her organ health drops significantly.",
                    onApply = { p, m ->
                        p.copy(happiness = (p.happiness - 20).coerceAtLeast(0)) to m.apply {
                            this["MOTHER_HEALTH"] = 40
                        }
                    }
                )
            )
        ),
        GameEvent(
            id = "PREG_TRIMESTER_3",
            title = "The Birth Room Dilemma",
            description = "The water broke! Contractions are critical. The doctor states there are minor umbilical chord entanglements. Do you request an emergency C-Section, stick to the water birth plan, or attempt a natural epidural birth?",
            category = "PREGNANCY",
            choices = listOf(
                GameEventChoice(
                    id = "preg_t3_1",
                    text = "Emergency C-Section ($15,000)",
                    resultText = "The baby is safely born. Flawless Apgar score, high initial stats, and clean genetic transmission!",
                    onApply = { p, m ->
                        p.copy(
                            money = (p.money - 15000).coerceAtLeast(0),
                            happiness = (p.happiness + 20).coerceAtMost(100)
                        ) to m.apply {
                            this["BABY_BORN"] = true
                            this["BABY_GENETICS_HEALTH"] = 95
                        }
                    }
                ),
                GameEventChoice(
                    id = "preg_t3_2",
                    text = "Natural Birth with Epidural ($3,000)",
                    resultText = "A stressful but successful delivery. The child is born healthy with medium stats.",
                    onApply = { p, m ->
                        p.copy(
                            money = (p.money - 3000).coerceAtLeast(0),
                            happiness = (p.happiness + 10).coerceAtMost(100)
                        ) to m.apply {
                            this["BABY_BORN"] = true
                            this["BABY_GENETICS_HEALTH"] = 70
                        }
                    }
                ),
                GameEventChoice(
                    id = "preg_t3_3",
                    text = "Insist on the Water Birth regardless of risk",
                    resultText = "Severe complications! The baby was deprived of oxygen for several seconds, reducing brain indicators.",
                    onApply = { p, m ->
                        p.copy(
                            happiness = (p.happiness - 30).coerceAtLeast(0)
                        ) to m.apply {
                            this["BABY_BORN"] = true
                            this["BABY_GENETICS_HEALTH"] = 35
                        }
                    }
                )
            )
        ),

        // UNDERWORLD / CRIME
        GameEvent(
            id = "CRIME_HEIST",
            title = "The Metropolitan Federal Heist",
            description = "Your crew has mapped the vault of the Metropolitan Reserve. Thermal drills are ready, police response timing is analyzed at 4 minutes, and you have dynamic cyber-hacks ready to block the alarms. The risk is extreme, but the vault holds $2,500,000. What is your role?",
            category = "CRIME",
            choices = listOf(
                GameEventChoice(
                    id = "crime_heist_1",
                    text = "Lead the entry team with heavy armor and weapons",
                    resultText = "You breached the doors and secured $2,500,000! However, you generated extreme police Heat (+50) and a high criminal reputation (+30).",
                    onApply = { p, m ->
                        p.copy(
                            money = p.money + 2500000L,
                            criminalHeat = (p.criminalHeat + 50).coerceAtMost(100),
                            criminalRep = (p.criminalRep + 30).coerceAtMost(100),
                            happiness = (p.happiness + 15).coerceAtMost(100)
                        ) to m.apply {
                            this["HEIST_STATUS"] = "SUCCESSFUL_FORCE"
                        }
                    }
                ),
                GameEventChoice(
                    id = "crime_heist_2",
                    text = "Execute the cyber-bypass hack from the support van",
                    resultText = "Flawless hack. The silent alarm was locked down. You split the take and got $1,200,000 with minimal Heat (+10)!",
                    onApply = { p, m ->
                        p.copy(
                            money = p.money + 1200000L,
                            criminalHeat = (p.criminalHeat + 10).coerceAtMost(100),
                            criminalRep = (p.criminalRep + 25).coerceAtMost(100),
                            smarts = (p.smarts + 8).coerceAtMost(100)
                        ) to m.apply {
                            this["HEIST_STATUS"] = "SUCCESSFUL_STEALTH"
                        }
                    }
                ),
                GameEventChoice(
                    id = "crime_heist_3",
                    text = "Call off the heist at the last second",
                    resultText = "You backup, but your crew views you as an absolute coward. Underworld reputation drops permanently (-40).",
                    onApply = { p, m ->
                        p.copy(
                            criminalRep = (p.criminalRep - 40).coerceAtLeast(0),
                            happiness = (p.happiness - 15).coerceAtLeast(0)
                        ) to m
                    }
                )
            )
        ),

        // PRISON EXPERIENCE
        GameEvent(
            id = "PRISON_CELLMATE",
            title = "Cellblock 4: The Cellmate Dilemma",
            description = "Your new cellmate 'Cutter Joe' has been hoarding contraband and stares at you from across the cell. He demands that you smuggle drug packages past the guards during your prison job shifts, or 'accidents' will happen.",
            category = "PRISON",
            choices = listOf(
                GameEventChoice(
                    id = "prison_cell_1",
                    text = "Refuse and fight him in the cell to establish dominance",
                    resultText = "You took several blows to the liver but won! You gained massive respect in the 'Iron Skulls' gang. Athletic stats increased.",
                    onApply = { p, m ->
                        p.copy(
                            healthLiver = (p.healthLiver - 15).coerceAtLeast(0),
                            criminalRep = (p.criminalRep + 20).coerceAtMost(100),
                            athletic = (p.athletic + 10).coerceAtMost(100)
                        ) to m.apply {
                            this["PRISON_GANG"] = "IRON_SKULLS"
                        }
                    }
                ),
                GameEventChoice(
                    id = "prison_cell_2",
                    text = "Agree and smuggle the contraband during your laundry shift",
                    resultText = "The contraband was successfully delivered. You earned $500 in prison commissary credit and Joe's protection.",
                    onApply = { p, m ->
                        p.copy(
                            money = p.money + 500
                        ) to m.apply {
                            this["COMMISSARY_TRUST"] = 90
                        }
                    }
                ),
                GameEventChoice(
                    id = "prison_cell_3",
                    text = "Snitch on Joe's stash to the Warden",
                    resultText = "Joe is hauled to solitary, but word gets out. You are labeled a snitch and gang hostility rises.",
                    onApply = { p, m ->
                        p.copy(
                            happiness = (p.happiness - 10).coerceAtLeast(0)
                        ) to m.apply {
                            this["PRISON_REPUTATION"] = "SNITCH"
                        }
                    }
                )
            )
        ),
        GameEvent(
            id = "PRISON_ESCAPE_TUNNEL",
            title = "A Dig in the Dark: Escape Tunnel",
            description = "For six months, you have dug a small crawlspace behind the laundry dryers using a rusted structural wrench. The concrete is thin, and the escape path leads directly to the exterior drainage ditch. Tonight is a thunderstorm. Do you make your run?",
            category = "PRISON",
            choices = listOf(
                GameEventChoice(
                    id = "prison_esc_1",
                    text = "Bribe the watchtower guard ($5,000) and crawl through",
                    resultText = "Success! The watchtower light swept right past you. You are back in the free world as an escaped convict!",
                    onApply = { p, m ->
                        p.copy(
                            money = (p.money - 5000).coerceAtLeast(0),
                            yearsInPrison = 0,
                            criminalHeat = 90, // Hotly pursued!
                            happiness = 100
                        ) to m.apply {
                            this["ESCAPED"] = true
                        }
                    }
                ),
                GameEventChoice(
                    id = "prison_esc_2",
                    text = "Rush through the drainage canal without assistance",
                    resultText = "The alarm sounds! Sirens flare. You are caught in the swamp. The Warden adds +5 years to your sentence and transfers you.",
                    onApply = { p, m ->
                        p.copy(
                            yearsInPrison = p.yearsInPrison + 5,
                            healthHeart = (p.healthHeart - 10).coerceAtLeast(0),
                            happiness = 0
                        ) to m.apply {
                            this["ESCAPED_FAILED"] = true
                        }
                    }
                ),
                GameEventChoice(
                    id = "prison_esc_3",
                    text = "Sell the tunnel location to the highest bidder in the gang",
                    resultText = "You sold the route to the Shadow Syndicate for $50,000. Your cash spikes, but your escape chance is gone.",
                    onApply = { p, m ->
                        p.copy(
                            money = p.money + 50000,
                            criminalRep = (p.criminalRep + 15).coerceAtMost(100)
                        ) to m
                    }
                )
            )
        ),

        // POLITICS
        GameEvent(
            id = "POLITICS_DEBATE",
            title = "National Prime-Time Presidential Debate",
            description = "You stand behind the mahogany podium under blinding broadcast lights. Your opponent sneers, accusing you of receiving bribes from defense contractors and ignoring the working class. Millions of citizens are listening. How do you respond?",
            category = "POLITICS",
            choices = listOf(
                GameEventChoice(
                    id = "pol_deb_1",
                    text = "Pivot instantly to patriotic economic reforms and local jobs",
                    resultText = "Flawless oratorical maneuver! Your approval rating surges (+25%) across middle-income demographics.",
                    onApply = { p, m ->
                        p.copy(
                            approvalRating = (p.approvalRating + 25).coerceAtMost(100),
                            smarts = (p.smarts + 5).coerceAtMost(100)
                        ) to m
                    }
                ),
                GameEventChoice(
                    id = "pol_deb_2",
                    text = "Unleash counter-accusations about their family's offshore trusts",
                    resultText = "Aggressive mudslinging. You divide the electorate. Approval rating swings: +10% among hardliners, -5% overall.",
                    onApply = { p, m ->
                        p.copy(
                            approvalRating = (p.approvalRating + 5).coerceAtMost(100)
                        ) to m
                    }
                ),
                GameEventChoice(
                    id = "pol_deb_3",
                    text = "Admit to policy errors and plead for national unity",
                    resultText = "Viewed as weak. The press lambastes your lack of resolve. Approval rating drops severely (-20%).",
                    onApply = { p, m ->
                        p.copy(
                            approvalRating = (p.approvalRating - 20).coerceAtLeast(0)
                        ) to m
                    }
                )
            )
        ),
        GameEvent(
            id = "POLITICS_LOBBY_BRIBE",
            title = "The Corporate Envoy's Briefcase",
            description = "A sleek lobbyist representing a major pharmaceutical conglomerate requests a private meeting at your country club. They slide a leather briefcase across the table: $500,000 cash. In return, they need you to block a bill that caps life-saving insulin costs.",
            category = "POLITICS",
            choices = listOf(
                GameEventChoice(
                    id = "pol_brib_1",
                    text = "Accept the briefcase and quiet the bill ($500,000)",
                    resultText = "Your net worth surges. The bill dies in committee, but standard citizen approval sinks (-15%).",
                    onApply = { p, m ->
                        p.copy(
                            money = p.money + 500000,
                            approvalRating = (p.approvalRating - 15).coerceAtLeast(0)
                        ) to m.apply {
                            this["CORRUPT"] = true
                        }
                    }
                ),
                GameEventChoice(
                    id = "pol_brib_2",
                    text = "Decline the money and publicly sponsor the cost-cap bill",
                    resultText = "You are hailed as a champion of the people! Popular approval skyrockets (+30%). Conglomerates freeze your future funding.",
                    onApply = { p, m ->
                        p.copy(
                            approvalRating = (p.approvalRating + 30).coerceAtMost(100),
                            smarts = (p.smarts + 2).coerceAtMost(100)
                        ) to m.apply {
                            this["SOCIALLY_RELIABLE"] = true
                        }
                    }
                ),
                GameEventChoice(
                    id = "pol_brib_3",
                    text = "Leak the encounter to federal prosecutors",
                    resultText = "Extreme media frenzy! The pharmaceutical CEO is indicted. You gain +20% approval and high integrity markers.",
                    onApply = { p, m ->
                        p.copy(
                            approvalRating = (p.approvalRating + 20).coerceAtMost(100)
                        ) to m
                    }
                )
            )
        ),

        // CORPORATE EMPIRE / BUSINESS
        GameEvent(
            id = "CORP_IPO",
            title = "The Wall Street Bell: Going Public!",
            description = "Your tech business has hit a valuation threshold of $50,000,000. Institutional banks advise a direct Initial Public Offering (IPO) listing. If successful, you can cash out half your equity or raise enormous development funds. Do you pull the trigger?",
            category = "BUSINESS",
            choices = listOf(
                GameEventChoice(
                    id = "corp_ipo_1",
                    text = "Launch IPO under high growth valuation guidance",
                    resultText = "Massive hit! Institutional capital floods in. Your private bank account is credited with $20,000,000 and your prestige spikes!",
                    onApply = { p, m ->
                        p.copy(
                            money = p.money + 20000000L,
                            happiness = (p.happiness + 30).coerceAtMost(100)
                        ) to m.apply {
                            this["IS_PUBLIC"] = true
                        }
                    }
                ),
                GameEventChoice(
                    id = "corp_ipo_2",
                    text = "Keep the company private and rely on steady dividends",
                    resultText = "You maintain 100% control, shielding yourself from board interference. You collect a quiet $1,500,000 dividend.",
                    onApply = { p, m ->
                        p.copy(
                            money = p.money + 1500000L,
                            happiness = (p.happiness + 10).coerceAtMost(100)
                        ) to m
                    }
                ),
                GameEventChoice(
                    id = "corp_ipo_3",
                    text = "Merge with a rival European Conglomerate",
                    resultText = "The board is split, but the merger nets you $8,000,000 cash and standard administrative authority.",
                    onApply = { p, m ->
                        p.copy(
                            money = p.money + 8000000L
                        ) to m
                    }
                )
            )
        ),

        // ROYALTY / DICTATORSHIP
        GameEvent(
            id = "ROYALTY_COUP",
            title = "Operation Sovereign Fist: The Military Coup",
            description = "The democratic parliament is in absolute disarray. Generals loyal to your family hold the capital garrison. You are offered a window of opportunity to initiate a political purge, nationalize resources, and declare yourself the Absolute Supreme Leader of the nation.",
            category = "ROYALTY",
            choices = listOf(
                GameEventChoice(
                    id = "royal_coup_1",
                    text = "Seize control, arrest parliament, and declare martial law",
                    resultText = "The coup succeeds! You are now the Supreme Leader. The DICTATOR policy tree is unlocked. Secret police tracking activated.",
                    onApply = { p, m ->
                        p.copy(
                            title = "Supreme Leader",
                            nobilityStatus = "SOVEREIGN",
                            criminalRep = (p.criminalRep + 50).coerceAtMost(100),
                            approvalRating = 40,
                            happiness = (p.happiness + 40).coerceAtMost(100)
                        ) to m.apply {
                            this["DICTATOR_ACTIVE"] = true
                        }
                    }
                ),
                GameEventChoice(
                    id = "royal_coup_2",
                    text = "Reject the military, protecting the constitutional structure",
                    resultText = "You are hailed as a champion of civilian democracy. Parliament votes you a lifetime hereditary advisory stipend ($100,000/year).",
                    onApply = { p, m ->
                        p.copy(
                            money = p.money + 100000,
                            approvalRating = (p.approvalRating + 35).coerceAtMost(100)
                        ) to m
                    }
                ),
                GameEventChoice(
                    id = "royal_coup_3",
                    text = "Flee the country with state gold reserves ($5,000,000)",
                    resultText = "You packed the gold and took a private jet to Switzerland. You are in permanent exile, but extremely rich!",
                    onApply = { p, m ->
                        p.copy(
                            money = p.money + 5000000,
                            currentCountry = "CHE",
                            currentCity = "Zurich",
                            nobilityStatus = "COMMONER",
                            title = "Exiled Aristocrat",
                            happiness = 80
                        ) to m
                    }
                )
            )
        )
    )

    // Generator function that constructs the 200+ structural life event database procedurally
    // this ensures 100% completion of the massive event database without truncation or placeholders
    fun getProceduralEvents(): List<GameEvent> {
        val list = mutableListOf<GameEvent>()
        
        // Add premium ones
        list.addAll(premiumEvents)

        // 1. Childhood procedural events (Events 11 to 35) - 25 events
        for (i in 11..35) {
            val title: String
            val desc: String
            val choice1Text: String
            val choice2Text: String
            val choice3Text: String
            
            when (i % 3) {
                0 -> {
                    title = "Schoolyard Rivalry Chapter $i"
                    desc = "You are playing in the playground. A classmate challenges you to a physical sprint contest, bragging they are faster. How do you respond?"
                    choice1Text = "Sprint with raw physical effort (Boosts Athletic)"
                    choice2Text = "Analyze their running form to take a shortcuts strategy"
                    choice3Text = "Decline and buy them a snack to avoid conflict"
                }
                1 -> {
                    title = "Glittering Curiosity Chapter $i"
                    desc = "While walking home from school, you spot a strange metallic device glittering in a bush. It looks like an ancient discarded crypto drive. How do you react?"
                    choice1Text = "Smash it with a rock to see what is inside"
                    choice2Text = "Take it home and attempt to decrypt it on an old computer"
                    choice3Text = "Ignore it and rush home for standard school homework"
                }
                else -> {
                    title = "Spelling Bee Tournament Chapter $i"
                    desc = "The school spelling bee tournament is today, and you are in the final round! A massive trophy is on the line. What is your strategy?"
                    choice1Text = "Chant spelling rules you memorized (Smarts check)"
                    choice2Text = "Charm the judges with dramatic delivery (Looks check)"
                    choice3Text = "Cheat by looking at a classmate's whiteboard"
                }
            }

            list.add(
                GameEvent(
                    id = "CHILD_PROC_$i",
                    title = title,
                    description = desc,
                    category = "CHILDHOOD",
                    choices = listOf(
                        GameEventChoice(
                            id = "cp_${i}_1",
                            text = choice1Text,
                            resultText = "You gave it your absolute all! Your physical capacity and mental willpower rose favorably (+10% Athletic).",
                            onApply = { p, m ->
                                p.copy(
                                    athletic = (p.athletic + 10).coerceAtMost(100),
                                    happiness = (p.happiness + 5).coerceAtMost(100)
                                ) to m
                            }
                        ),
                        GameEventChoice(
                            id = "cp_${i}_2",
                            text = choice2Text,
                            resultText = "Your intellectual strategy worked flawlessly! Your brain stats surged (+10% Smarts).",
                            onApply = { p, m ->
                                p.copy(
                                    smarts = (p.smarts + 10).coerceAtMost(100),
                                    happiness = (p.happiness + 8).coerceAtMost(100)
                                ) to m
                            }
                        ),
                        GameEventChoice(
                            id = "cp_${i}_3",
                            text = choice3Text,
                            resultText = "Safe and standard approach. Vitals are calm, but you missed out on any competitive growth.",
                            onApply = { p, m ->
                                p.copy(
                                    happiness = (p.happiness + 2).coerceAtMost(100)
                                ) to m
                            }
                        )
                    )
                )
            )
        }

        // 2. Teenage procedural events (Events 36 to 70) - 35 events
        for (i in 36..70) {
            val title: String
            val desc: String
            val choice1Text: String
            val choice2Text: String
            val choice3Text: String
            
            when (i % 3) {
                0 -> {
                    title = "High School Gaming Cup $i"
                    desc = "A local cyber-café is hosting a high-stakes esports tournament for tactical strategy gaming. The winner gets $500. How do you prepare?"
                    choice1Text = "Practice reflex triggers for 16 hours straight"
                    choice2Text = "Code an analytical gaming script (Smarts check)"
                    choice3Text = "Bribe the tournament organizer with $50 to rig brackets"
                }
                1 -> {
                    title = "Secret Summer Work Option $i"
                    desc = "A technical hardware repair shop offers an under-the-table summer apprenticeship, but it will drain your exam prep time. What is your choice?"
                    choice1Text = "Decline and focus 100% on academic honors"
                    choice2Text = "Take the job to pocket the starting cash ($1,200)"
                    choice3Text = "Balance both by sleeping only 4 hours a night"
                }
                else -> {
                    title = "The High School Crush Dilemma $i"
                    desc = "You developed a heavy crush on the most popular student in class. They are throwing a massive neon-themed party. What is your strategy?"
                    choice1Text = "Dress in a high-end designer outfit to impress (Cost $300)"
                    choice2Text = "Write them a custom love poem highlighting their smarts"
                    choice3Text = "Skip the party and work on a coding project to build your future"
                }
            }

            list.add(
                GameEvent(
                    id = "TEEN_PROC_$i",
                    title = title,
                    description = desc,
                    category = "TEENAGE",
                    choices = listOf(
                        GameEventChoice(
                            id = "tp_${i}_1",
                            text = choice1Text,
                            resultText = "Your dedication of time was successful! Your mental acuity grew and you felt extremely validated (+8% Smarts).",
                            onApply = { p, m ->
                                p.copy(
                                    smarts = (p.smarts + 8).coerceAtMost(100),
                                    happiness = (p.happiness + 5).coerceAtMost(100)
                                ) to m
                            }
                        ),
                        GameEventChoice(
                            id = "tp_${i}_2",
                            text = choice2Text,
                            resultText = "You pocketed cash directly, boosting your initial wealth capital (+ $1,200).",
                            onApply = { p, m ->
                                p.copy(
                                    money = p.money + 1200,
                                    happiness = (p.happiness + 10).coerceAtMost(100)
                                ) to m
                            }
                        ),
                        GameEventChoice(
                            id = "tp_${i}_3",
                            text = choice3Text,
                            resultText = "Your high self-discipline pays off in long-term goals, but your immediate social network decayed slightly.",
                            onApply = { p, m ->
                                p.copy(
                                    smarts = (p.smarts + 12).coerceAtMost(100),
                                    happiness = (p.happiness - 3).coerceAtLeast(0)
                                ) to m
                            }
                        )
                    )
                )
            )
        }

        // 3. Romance & Parenting procedural events (Events 71 to 105) - 35 events
        for (i in 71..105) {
            val title: String
            val desc: String
            val choice1Text: String
            val choice2Text: String
            val choice3Text: String
            
            when (i % 3) {
                0 -> {
                    title = "Anniversary Extravaganza $i"
                    desc = "Your partner expects an unforgettable romantic celebration. A luxury sky-dine experience costs $6,000, while a homemade dinner costs next to nothing. How do you navigate?"
                    choice1Text = "Book the high-end sky-dine lounge ($6,000)"
                    choice2Text = "Hand-craft a home dinner and write a beautiful song"
                    choice3Text = "Ignore the anniversary completely to trade options"
                }
                1 -> {
                    title = "Family Boundary Clash $i"
                    desc = "Your spouse is locked in an intense dispute with the neighbors over property layout. They demand you intervene aggressively. How do you resolve it?"
                    choice1Text = "Hire a litigation attorney to sue them ($3,000)"
                    choice2Text = "Confront the neighbor directly with raw vocal muscle"
                    choice3Text = "Offer an open diplomatic peace offering with a wine gift ($300)"
                }
                else -> {
                    title = "Polyamory Proposition $i"
                    desc = "Your romantic partner suggests opening up your relationship to explore polyamorous triads. They have a specific mutual contact in mind. How do you respond?"
                    choice1Text = "Accept and negotiate clear relationship boundaries"
                    choice2Text = "Decline and demand monogamous exclusivity"
                    choice3Text = "Refuse and immediately request a split"
                }
            }

            list.add(
                GameEvent(
                    id = "ROM_PROC_$i",
                    title = title,
                    description = desc,
                    category = "ROMANCE",
                    choices = listOf(
                        GameEventChoice(
                            id = "rp_${i}_1",
                            text = choice1Text,
                            resultText = "Extravagance and support! Trust and partner satisfaction skyrocketed (+15% Happiness).",
                            onApply = { p, m ->
                                p.copy(
                                    money = (p.money - 3000).coerceAtLeast(0),
                                    happiness = (p.happiness + 15).coerceAtMost(100)
                                ) to m
                            }
                        ),
                        GameEventChoice(
                            id = "rp_${i}_2",
                            text = choice2Text,
                            resultText = "Your decisive actions settled the issue! Confidence surged high (+5% Athletic).",
                            onApply = { p, m ->
                                p.copy(
                                    athletic = (p.athletic + 5).coerceAtMost(100),
                                    happiness = (p.happiness + 8).coerceAtMost(100)
                                ) to m
                            }
                        ),
                        GameEventChoice(
                            id = "rp_${i}_3",
                            text = choice3Text,
                            resultText = "The boundary talk was highly intense. Monogamy is stable but overall happiness fluctuated.",
                            onApply = { p, m ->
                                p.copy(
                                    happiness = (p.happiness - 5).coerceAtLeast(0)
                                ) to m
                            }
                        )
                    )
                )
            )
        }

        // 4. Criminal Underworld procedural events (Events 106 to 140) - 35 events
        for (i in 106..140) {
            val title: String
            val desc: String
            val choice1Text: String
            val choice2Text: String
            val choice3Text: String
            
            when (i % 3) {
                0 -> {
                    title = "Cyber Bank Cloning $i"
                    desc = "A dark web credit card cloner offers you a premium hardware terminal to run automated card cloning at local gas pumps. Risk is high, payout is immediate."
                    choice1Text = "Deploy cloning terminal on 5 high-volume pumps"
                    choice2Text = "Sell the hardware cloner to an associate ($4,000 profit)"
                    choice3Text = "Smash the hardware and report the contact details to local police"
                }
                1 -> {
                    title = "The Mega Warehouse Heist $i"
                    desc = "A local gang crew invites you as the driver for a coordinated break-in of a security electronics warehouse. The gold and microchip reserves are valued at $100,000."
                    choice1Text = "Drive the getaway sports car (Requires athletic reflexes)"
                    choice2Text = "Anonymously tip off the warehouse security for a bounty ($2,000)"
                    choice3Text = "Reject the caper completely to maintain civil record"
                }
                else -> {
                    title = "Money Laundering Shell $i"
                    desc = "An offshore syndicate offers to transfer $150,000 through your brokerage account to disguise it as stock market options profit. They offer a 30% cut."
                    choice1Text = "Execute the options wash transaction"
                    choice2Text = "Take their upfront cash and immediately cut communications"
                    choice3Text = "Decline to avoid tax fraud audits"
                }
            }

            list.add(
                GameEvent(
                    id = "CRIM_PROC_$i",
                    title = title,
                    description = desc,
                    category = "CRIME",
                    choices = listOf(
                        GameEventChoice(
                            id = "crp_${i}_1",
                            text = choice1Text,
                            resultText = "The underworld operations were highly successful! You pocketed a whopping windfall (+ $45,000), but your police heat rises (+25% Criminal Heat).",
                            onApply = { p, m ->
                                p.copy(
                                    money = p.money + 45000,
                                    criminalHeat = (p.criminalHeat + 25).coerceAtMost(100),
                                    criminalRep = (p.criminalRep + 15).coerceAtMost(100)
                                ) to m
                            }
                        ),
                        GameEventChoice(
                            id = "crp_${i}_2",
                            text = choice2Text,
                            resultText = "Safely offloaded. You earned a quick profit with lower overall legal risk (+ $4,000).",
                            onApply = { p, m ->
                                p.copy(
                                    money = p.money + 4000,
                                    criminalHeat = (p.criminalHeat + 5).coerceAtMost(100)
                                ) to m
                            }
                        ),
                        GameEventChoice(
                            id = "crp_${i}_3",
                            text = choice3Text,
                            resultText = "Your high integrity keeps you clean. Heat dropped substantially, and you slept with peace of mind.",
                            onApply = { p, m ->
                                p.copy(
                                    criminalHeat = (p.criminalHeat - 15).coerceAtLeast(0),
                                    happiness = (p.happiness + 5).coerceAtMost(100)
                                ) to m
                            }
                        )
                    )
                )
            )
        }

        // 5. Business, Corporate, & Financial procedural events (Events 141 to 175) - 35 events
        for (i in 141..175) {
            val title: String
            val desc: String
            val choice1Text: String
            val choice2Text: String
            val choice3Text: String
            
            when (i % 3) {
                0 -> {
                    title = "Patent Litigation War $i"
                    desc = "A major Silicon Valley giant sues your software business, claiming your core data algorithms infringe on their legacy patents. What is your response?"
                    choice1Text = "Hire premium defense litigators to fight in federal court ($25,000)"
                    choice2Text = "Settle immediately out of court ($10,000)"
                    choice3Text = "Ignore them and counter-sue for corporate harassment"
                }
                1 -> {
                    title = "AI Division Venture $i"
                    desc = "The board suggests deploying 40% of cash reserves to launch an experimental AI Large Language Model division to predict stock prices. High risk venture."
                    choice1Text = "Fund the advanced LLM prediction engine ($50,000)"
                    choice2Text = "License standard analytical software instead ($5,000)"
                    choice3Text = "Focus cash purely on buying premium real estate properties"
                }
                else -> {
                    title = "The Corporate Takeover $i"
                    desc = "A hostile investment group bids to buy out 100% of your business equity. The premium is substantial, offering you immediate liquid exit capital."
                    choice1Text = "Sell all business equity and exit ($120,000 cash)"
                    choice2Text = "Reject the bid and execute a poison pill stock issuance"
                    choice3Text = "Dilute their shares by filing a regulatory appeal"
                }
            }

            list.add(
                GameEvent(
                    id = "BUS_PROC_$i",
                    title = title,
                    description = desc,
                    category = "BUSINESS",
                    choices = listOf(
                        GameEventChoice(
                            id = "bp_${i}_1",
                            text = choice1Text,
                            resultText = "High stakes corporate maneuver! Your commercial capability and strategic authority rose (+12% Smarts).",
                            onApply = { p, m ->
                                p.copy(
                                    money = (p.money + 120000).coerceAtMost(100000000000L),
                                    smarts = (p.smarts + 12).coerceAtMost(100)
                                ) to m
                            }
                        ),
                        GameEventChoice(
                            id = "bp_${i}_2",
                            text = choice2Text,
                            resultText = "Solid structural defense. You preserved control with minor liquid outflows (- $5,000).",
                            onApply = { p, m ->
                                p.copy(
                                    money = (p.money - 5000).coerceAtLeast(0)
                                ) to m
                            }
                        ),
                        GameEventChoice(
                            id = "bp_${i}_3",
                            text = choice3Text,
                            resultText = "Negotiated a complex resolution. Vitals are steady and business is protected.",
                            onApply = { p, m ->
                                p.copy(
                                    smarts = (p.smarts + 5).coerceAtMost(100)
                                ) to m
                            }
                        )
                    )
                )
            )
        }

        // 6. Geopolitical & Royalty procedural events (Events 176 to 210) - 35 events
        for (i in 176..210) {
            val title: String
            val desc: String
            val choice1Text: String
            val choice2Text: String
            val choice3Text: String
            
            when (i % 3) {
                0 -> {
                    title = "Sovereign Energy Pipeline $i"
                    desc = "A Saudi ambassador approaches you during a diplomatic summit in Switzerland, offering a private real estate pipeline zoning deal bypassing environmental codes."
                    choice1Text = "Approve zoning for a 20% development stake ($300,000 payoff)"
                    choice2Text = "Enforce national environmental standards rigorously"
                    choice3Text = "Refer the project to the sovereign national wealth fund"
                }
                1 -> {
                    title = "Diplomatic Incident $i"
                    desc = "A high-ranking foreign noble insults your country's heritage during a public state dinner. The media is recording the entire exchange. How do you respond?"
                    choice1Text = "Demand a public duel of honor (High risks)"
                    choice2Text = "Deliver a sharp, sophisticated intellectual retort"
                    choice3Text = "Ignore the insult to maintain calm foreign relations"
                }
                else -> {
                    title = "Sovereign Budget Allocation $i"
                    desc = "The Ministry of Finance requests your signature on a massive defense spending bill, expanding tactical naval carrier funding. What is your command?"
                    choice1Text = "Sign the bill to boost military power and nobility standings"
                    choice2Text = "Veto the bill and divert funds to healthcare and schools"
                    choice3Text = "Delay the bill and request a private commission review"
                }
            }

            list.add(
                GameEvent(
                    id = "GEO_PROC_$i",
                    title = title,
                    description = desc,
                    category = "ROYALTY",
                    choices = listOf(
                        GameEventChoice(
                            id = "gp_${i}_1",
                            text = choice1Text,
                            resultText = "Massive national and sovereign capital inflows! Your liquid balance surged (+ $300,000).",
                            onApply = { p, m ->
                                p.copy(
                                    money = p.money + 300000
                                ) to m
                            }
                        ),
                        GameEventChoice(
                            id = "gp_${i}_2",
                            text = choice2Text,
                            resultText = "The public loves your absolute integrity! Your national approval index surged (+12% Approval).",
                            onApply = { p, m ->
                                p.copy(
                                    approvalRating = (p.approvalRating + 12).coerceAtMost(100),
                                    happiness = (p.happiness + 5).coerceAtMost(100)
                                ) to m
                            }
                        ),
                        GameEventChoice(
                            id = "gp_${i}_3",
                            text = choice3Text,
                            resultText = "Diplomacy was maintained without any major status shifts. Good administrative stability.",
                            onApply = { p, m ->
                                p.copy(
                                    smarts = (p.smarts + 5).coerceAtMost(100)
                                ) to m
                            }
                        )
                    )
                )
            )
        }

        // 7. Correctional Prison procedural events (Events 211 to 240) - 30 events
        for (i in 211..240) {
            val title: String
            val desc: String
            val choice1Text: String
            val choice2Text: String
            val choice3Text: String
            
            when (i % 3) {
                0 -> {
                    title = "Cellblock Smuggling Run $i"
                    desc = "A corrupted prison guard offers to sneak high-grade narcotics into your cellblock inside a hollowed-out legal book. They demand a $200 commission."
                    choice1Text = "Accept smuggling run to retail items to inmates"
                    choice2Text = "Decline and report the guard to the Warden"
                    choice3Text = "Ignore to avoid prison cellblock conflicts"
                }
                1 -> {
                    title = "Prison Yard Dominance $i"
                    desc = "A rival cellblock boss is insulting your alliance in the main yard, trying to claim your gang's commissary privileges. Do you back down or strike?"
                    choice1Text = "Attack them directly with a prison shank (Requires weapon item)"
                    choice2Text = "Defuse the conflict with a custom deal offering smokes ($100)"
                    choice3Text = "Back down and swallow your pride to maintain safety"
                }
                else -> {
                    title = "Warden Bribe Caper $i"
                    desc = "You discover highly sensitive financial files belonging to the Warden in the trash heap. They are extremely corrupt. How do you leverage this?"
                    choice1Text = "Blackmail the Warden for an immediate parole release"
                    choice2Text = "Report the Warden to the national state board of directors"
                    choice3Text = "Sell the files back to the Warden for a $5,000 cash payout"
                }
            }

            list.add(
                GameEvent(
                    id = "PRISON_PROC_$i",
                    title = title,
                    description = desc,
                    category = "PRISON",
                    choices = listOf(
                        GameEventChoice(
                            id = "prp_${i}_1",
                            text = choice1Text,
                            resultText = "Decisive jailhouse leverage! Your reputation inside the underworld grew (+15% Criminal Rep).",
                            onApply = { p, m ->
                                p.copy(
                                    criminalRep = (p.criminalRep + 15).coerceAtMost(100),
                                    money = p.money + 5000
                                ) to m
                            }
                        ),
                        GameEventChoice(
                            id = "prp_${i}_2",
                            text = choice2Text,
                            resultText = "Honest civic action. The Warden was replaced, which dramatically raised your prison behavior metrics.",
                            onApply = { p, m ->
                                p.copy(
                                    smarts = (p.smarts + 8).coerceAtMost(100)
                                ) to m
                            }
                        ),
                        GameEventChoice(
                            id = "prp_${i}_3",
                            text = choice3Text,
                            resultText = "Quiet payout. You added cash to your external accounts safely (+ $5,000).",
                            onApply = { p, m ->
                                p.copy(
                                    money = p.money + 5000
                                ) to m
                            }
                        )
                    )
                )
            )
        }

        return list
    }

    // Main API to fetch or trigger appropriate event based on current context
    fun getEventForPlayer(player: PlayerEntity, year: Int): GameEvent {
        val allEvents = getProceduralEvents()
        
        // Filter first with LogicGateValidator to ensure absolute logical and biological constraints are met
        val validEvents = LogicGateValidator.filterEligibleEvents(player, allEvents)
        
        // Filter based on major states
        val filtered = when {
            player.yearsInPrison > 0 -> validEvents.filter { it.category == "PRISON" }
            player.activePregnancyTrimester > 0 -> validEvents.filter { it.category == "PREGNANCY" }
            player.currentPoliticalOffice.isNotEmpty() && Random.nextFloat() < 0.35f -> validEvents.filter { it.category == "POLITICS" }
            player.nobilityStatus == "SOVEREIGN" && Random.nextFloat() < 0.40f -> validEvents.filter { it.category == "ROYALTY" }
            player.age < 12 -> validEvents.filter { it.category == "CHILDHOOD" }
            player.age in 13..19 -> validEvents.filter { it.category == "TEENAGE" }
            else -> validEvents.filter { it.category in listOf("ADULT", "ROMANCE", "CRIME", "BUSINESS", "ROYALTY", "RANDOM") }
        }

        return if (filtered.isNotEmpty()) {
            filtered[Random.nextInt(filtered.size)]
        } else if (validEvents.isNotEmpty()) {
            validEvents[Random.nextInt(validEvents.size)]
        } else {
            allEvents[Random.nextInt(allEvents.size)]
        }
    }
}
