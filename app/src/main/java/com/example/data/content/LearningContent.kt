package com.example.data.content

data class QuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class QuizTrack(
    val id: String,
    val title: String,
    val subtitle: String,
    val difficulty: String,
    val estimatedMinutes: Int,
    val categoryTag: String,
    val questions: List<QuizQuestion>
)

data class GlossaryTerm(
    val term: String,
    val category: String,
    val definition: String,
    val example: String
)

data class RegulatoryCard(
    val title: String,
    val tag: String,
    val summary: String,
    val keyPoints: List<String>
)

object LearningContent {

    val quizTracks: List<QuizTrack> = listOf(
        QuizTrack(
            id = "blockchain_basics",
            title = "Blockchain Basics",
            subtitle = "Understand ledgers, blocks, and consensus without jargon.",
            difficulty = "Beginner",
            estimatedMinutes = 3,
            categoryTag = "Core",
            questions = listOf(
                QuizQuestion(
                    id = "bb1",
                    prompt = "What makes a blockchain different from a regular bank spreadsheet?",
                    options = listOf(
                        "It is stored only on one company's server",
                        "Copies are shared and verified across many independent computers",
                        "It can only be edited once per year",
                        "It works exclusively without the internet"
                    ),
                    correctIndex = 1,
                    explanation = "A blockchain is a distributed ledger maintained by many independent nodes, so no single entity can silently alter past transactions."
                ),
                QuizQuestion(
                    id = "bb2",
                    prompt = "What links one block securely to the previous block?",
                    options = listOf(
                        "A phone number",
                        "A cryptographic hash of the previous block",
                        "An email confirmation code",
                        "A bank routing number"
                    ),
                    correctIndex = 1,
                    explanation = "Each block contains the cryptographic hash of the block before it. Changing old data alters its hash and immediately breaks the chain."
                ),
                QuizQuestion(
                    id = "bb3",
                    prompt = "What does Bitcoin's fixed cap of 21 million coins mean?",
                    options = listOf(
                        "No more than 21 million BTC can ever be mined under protocol rules",
                        "Only 21 million people can own Bitcoin",
                        "Bitcoin's price can never drop below ₹21 lakh",
                        "Each transaction costs 21 coins"
                    ),
                    correctIndex = 0,
                    explanation = "Bitcoin's issuance schedule gradually slows through halvings and caps total supply at 21 million BTC, which is why scarcity is frequently discussed."
                ),
                QuizQuestion(
                    id = "bb4",
                    prompt = "What is a 'gas fee' on networks like Ethereum?",
                    options = listOf(
                        "A government income tax",
                        "The fee paid to validators to process your transaction or smart contract",
                        "A subscription charged monthly to hold coins",
                        "The cost of buying physical hardware"
                    ),
                    correctIndex = 1,
                    explanation = "Gas fees compensate network validators for computational work and help prevent spam when the network is busy."
                ),
                QuizQuestion(
                    id = "bb5",
                    prompt = "Why do people refer to stablecoins like USDT or USDC in crypto markets?",
                    options = listOf(
                        "They are guaranteed by law to rise 10% yearly",
                        "They aim to stay pegged close to a reference asset such as the US dollar",
                        "They cannot be sent internationally",
                        "They are physical metal coins"
                    ),
                    correctIndex = 1,
                    explanation = "Stablecoins aim to track a stable benchmark like USD to reduce volatility during transfers, though reserve backing and de-pegging risks still exist."
                )
            )
        ),
        QuizTrack(
            id = "wallets_security",
            title = "Wallets & Security",
            subtitle = "Protect private keys, spot scams, and verify links safely.",
            difficulty = "Beginner",
            estimatedMinutes = 4,
            categoryTag = "Security",
            questions = listOf(
                QuizQuestion(
                    id = "ws1",
                    prompt = "What does a crypto wallet actually store?",
                    options = listOf(
                        "Digital coin image files",
                        "Cryptographic keys that prove control over addresses on the blockchain",
                        "Your Aadhaar or PAN card number",
                        "Bank cheque numbers"
                    ),
                    correctIndex = 1,
                    explanation = "Coins always live on the blockchain. Your wallet holds the public and private keys used to view balances and authorize transactions."
                ),
                QuizQuestion(
                    id = "ws2",
                    prompt = "If someone asks for your 12- or 24-word seed phrase claiming to be customer support, what should you do?",
                    options = listOf(
                        "Share half of the words to verify identity",
                        "Refuse immediately—no legitimate support team ever asks for it",
                        "Send it inside a private message",
                        "Upload it to cloud notes for backup"
                    ),
                    correctIndex = 1,
                    explanation = "Your seed phrase grants complete control over your wallet. Sharing it with anyone lets them permanently move assets without your approval."
                ),
                QuizQuestion(
                    id = "ws3",
                    prompt = "Which is the biggest advantage of a hardware (cold) wallet over an online hot wallet?",
                    options = listOf(
                        "Zero price volatility",
                        "Private keys stay offline, away from internet malware and phishing",
                        "Free unlimited transactions",
                        "Automatic tax filing"
                    ),
                    correctIndex = 1,
                    explanation = "Cold wallets keep private keys isolated offline and require physical confirmation on the device to sign transactions."
                ),
                QuizQuestion(
                    id = "ws4",
                    prompt = "Which claim is a classic red flag of a crypto scam?",
                    options = listOf(
                        "Detailed whitepaper explaining risks and limitations",
                        "Guaranteed daily returns with 'zero risk' and urgent referral bonuses",
                        "Open-source code reviewed by independent auditors",
                        "Warning that prices can fall sharply"
                    ),
                    correctIndex = 1,
                    explanation = "No legitimate crypto asset can guarantee fixed daily profits. Urgency, double-your-money offers, and secrecy are major warning signs."
                ),
                QuizQuestion(
                    id = "ws5",
                    prompt = "Why should you always double-check the network (e.g., ERC-20 vs TRC-20) before sending funds?",
                    options = listOf(
                        "Sending to the wrong network can make funds difficult or impossible to recover",
                        "It changes the color of your wallet app",
                        "Only one network works on weekends",
                        "It automatically doubles the transfer amount"
                    ),
                    correctIndex = 0,
                    explanation = "Blockchains are separate systems; sending an asset on an unsupported network can permanently strand or lose it."
                )
            )
        ),
        QuizTrack(
            id = "market_reading",
            title = "Market Reading",
            subtitle = "Read market cap, volatility, 24h swings, and paper P&L.",
            difficulty = "Intermediate",
            estimatedMinutes = 4,
            categoryTag = "Market",
            questions = listOf(
                QuizQuestion(
                    id = "mr1",
                    prompt = "How is a cryptocurrency's Market Cap calculated?",
                    options = listOf(
                        "24-hour trading volume multiplied by 7",
                        "Current price multiplied by circulating supply",
                        "All-time high price divided by 2",
                        "Number of wallet apps installed"
                    ),
                    correctIndex = 1,
                    explanation = "Market cap equals Price × Circulating Supply. A cheap ₹5 coin with trillions in supply can have a larger market cap than a ₹50,000 coin with scarce supply."
                ),
                QuizQuestion(
                    id = "mr2",
                    prompt = "What does 'unrealized P&L' represent in a portfolio tracker?",
                    options = listOf(
                        "Final cash deposited in your bank account",
                        "Paper gain or loss based on current market price vs your average entry price",
                        "Fees paid to the app developer",
                        "Interest earned from fixed deposits"
                    ),
                    correctIndex = 1,
                    explanation = "Unrealized profit or loss fluctuates continuously with the live market price and only becomes realized when an asset is actually disposed of."
                ),
                QuizQuestion(
                    id = "mr3",
                    prompt = "If a coin falls 50% in value, how much must it rise just to return to its starting price?",
                    options = listOf(
                        "50%",
                        "75%",
                        "100%",
                        "25%"
                    ),
                    correctIndex = 2,
                    explanation = "Going from ₹100 down to ₹50 is a 50% drop, but recovering from ₹50 back to ₹100 requires gaining ₹50—a 100% increase."
                ),
                QuizQuestion(
                    id = "mr4",
                    prompt = "Why is high volatility an important risk factor for beginners?",
                    options = listOf(
                        "Prices move rapidly both upward and downward, often within hours",
                        "Volatility means coins expire after 30 days",
                        "Volatile coins cannot be tracked in INR",
                        "It guarantees long-term profits"
                    ),
                    correctIndex = 0,
                    explanation = "Sharp price swings can lead to large drawdowns quickly, making education and risk awareness essential before considering exposure."
                ),
                QuizQuestion(
                    id = "mr5",
                    prompt = "What does a coin's 7-day sparkline chart primarily show?",
                    options = listOf(
                        "The exact future price next week",
                        "The general shape and trend of its price over the past seven days",
                        "Your personal profit history",
                        "Exchange bank balances"
                    ),
                    correctIndex = 1,
                    explanation = "Sparklines offer a quick visual summary of recent direction and volatility, though past trends never guarantee future results."
                )
            )
        ),
        QuizTrack(
            id = "india_awareness",
            title = "India Regulatory Awareness",
            subtitle = "Understand VDA terminology, tax framing, and compliance basics.",
            difficulty = "Essential",
            estimatedMinutes = 3,
            categoryTag = "Tax & Policy",
            questions = listOf(
                QuizQuestion(
                    id = "in1",
                    prompt = "In India, are private cryptocurrencies recognized as legal tender?",
                    options = listOf(
                        "Yes, equal to the Indian Rupee",
                        "No—only RBI-issued currency (including e-Rupee CBDC) is legal tender",
                        "Yes, for purchases under ₹500",
                        "Only on weekends"
                    ),
                    correctIndex = 1,
                    explanation = "Private cryptocurrencies are not legal tender in India; businesses are not legally required to accept them as payment."
                ),
                QuizQuestion(
                    id = "in2",
                    prompt = "Under India's Income Tax framework, what term covers crypto assets and NFTs?",
                    options = listOf(
                        "Mutual Fund Units (MFU)",
                        "Virtual Digital Assets (VDA)",
                        "Sovereign Gold Bonds (SGB)",
                        "Savings Deposits"
                    ),
                    correctIndex = 1,
                    explanation = "India introduced the Virtual Digital Asset (VDA) definition in Finance Act 2022 to classify crypto tokens, NFTs, and similar digital codes."
                ),
                QuizQuestion(
                    id = "in3",
                    prompt = "Generally under Section 115BBH, what headline tax rate applies to gains from transferring VDAs (plus applicable surcharge/cess)?",
                    options = listOf(
                        "0% tax-free",
                        "10% flat",
                        "30% flat",
                        "5% GST only"
                    ),
                    correctIndex = 2,
                    explanation = "India taxes net gains on VDA transfers at a flat 30% (plus surcharge and 4% cess) with only the cost of acquisition generally deductible. Always verify current Finance Act updates."
                ),
                QuizQuestion(
                    id = "in4",
                    prompt = "What is the primary purpose of 1% TDS under Section 194S on eligible VDA transfers?",
                    options = listOf(
                        "To act as an extra permanent fine",
                        "To create a traceable tax reporting trail on VDA transactions",
                        "To insure wallets against hacking",
                        "To pay blockchain mining rewards"
                    ),
                    correctIndex = 1,
                    explanation = "TDS (Tax Deducted at Source) helps authorities track VDA transactions via PAN records; it is generally reflected as credit against total tax liability."
                ),
                QuizQuestion(
                    id = "in5",
                    prompt = "Which agency oversees anti-money-laundering (PMLA) compliance registration for crypto service providers operating in India?",
                    options = listOf(
                        "FIU-IND (Financial Intelligence Unit – India)",
                        "TRAI",
                        "IRDAI",
                        "Sports Authority of India"
                    ),
                    correctIndex = 0,
                    explanation = "Virtual Digital Asset service providers serving India are required to register as reporting entities with FIU-IND under anti-money-laundering rules."
                )
            )
        )
    )

    val glossaryTerms: List<GlossaryTerm> = listOf(
        GlossaryTerm("Address", "Core", "A public string of characters used to receive cryptocurrency, similar to an email address.", "Sharing a public address lets someone send BTC without accessing your keys."),
        GlossaryTerm("Altcoin", "Market", "Any cryptocurrency other than Bitcoin, ranging from Ethereum to smaller experimental tokens.", "Ethereum and Solana are often grouped under large-cap altcoins."),
        GlossaryTerm("ATH (All-Time High)", "Market", "The highest market price an asset has ever reached since launching.", "Comparing live INR price to ATH shows how far below its peak a coin trades."),
        GlossaryTerm("Blockchain", "Core", "A shared, append-only digital ledger secured by cryptography across a distributed network.", "Every confirmed transaction is recorded in linked blocks."),
        GlossaryTerm("Cold Wallet", "Security", "A wallet whose private keys are stored offline—such as a hardware device or paper backup.", "Long-term educational custody guides highlight cold storage against malware."),
        GlossaryTerm("Consensus Mechanism", "Core", "The rule set nodes follow to agree on which transactions are valid without a central boss.", "Bitcoin uses Proof of Work; Ethereum uses Proof of Stake."),
        GlossaryTerm("DeFi", "Core", "Decentralized Finance—blockchain apps for lending, swapping, or borrowing using smart contracts.", "DeFi removes intermediaries but introduces smart-contract bug risks."),
        GlossaryTerm("DYOR", "Market", "Short for 'Do Your Own Research'—reminding learners to verify primary sources before forming views.", "Always read official docs and risks rather than hype posts."),
        GlossaryTerm("FIU-IND", "Tax & Policy", "Financial Intelligence Unit – India, the body handling PMLA anti-money-laundering reporting for VDA providers.", "Regulated platforms serving India must maintain KYC and FIU-IND registration."),
        GlossaryTerm("Gas Fee", "Core", "A small transaction fee paid to network validators to execute transfers or smart contracts.", "Gas rises during high network congestion."),
        GlossaryTerm("Halving", "Core", "A scheduled event (about every 4 years in Bitcoin) that cuts new mining rewards in half.", "Bitcoin's block reward drops from 6.25 to 3.125 BTC and so on."),
        GlossaryTerm("Hot Wallet", "Security", "A software wallet connected to the internet, such as a mobile app or browser extension.", "Convenient for frequent access but exposed to phishing attacks."),
        GlossaryTerm("Liquidity", "Market", "How easily an asset can be bought or sold without sharply moving its market price.", "Bitcoin generally has deeper liquidity than tiny newly launched tokens."),
        GlossaryTerm("Market Cap", "Market", "Total estimated value of a coin's circulating supply: Current Price × Circulating Supply.", "Useful for comparing size across assets with very different coin prices."),
        GlossaryTerm("Paper Portfolio", "Market", "A simulated tracking list using live prices and zero real money to learn safely.", "CoinPath tracks simulated holdings only—no funds ever move."),
        GlossaryTerm("Phishing", "Security", "Fraudulent messages or lookalike websites designed to steal passwords or seed phrases.", "Always verify URLs carefully before connecting any wallet."),
        GlossaryTerm("Private Key", "Security", "A secret cryptographic number proving ownership and allowing transactions to be signed.", "Never share a private key with anyone."),
        GlossaryTerm("Proof of Stake (PoS)", "Core", "A consensus system where validators lock coins as collateral to secure the network.", "Uses far less electricity than Proof of Work mining."),
        GlossaryTerm("Section 115BBH", "Tax & Policy", "Indian Income Tax section outlining taxation of income from transferring Virtual Digital Assets (generally 30% flat + surcharge/cess).", "Educational summary only—consult a CA for personal filings."),
        GlossaryTerm("Section 194S (TDS)", "Tax & Policy", "Indian tax rule covering 1% Tax Deducted at Source on specified VDA transfers above threshold limits.", "Creates a verifiable reporting trail linked to PAN."),
        GlossaryTerm("Seed Phrase", "Security", "A 12- or 24-word human-readable backup that recreates all private keys in a wallet.", "Store offline safely; anyone reading it can access the wallet."),
        GlossaryTerm("Smart Contract", "Core", "Self-executing code deployed on a blockchain that runs automatically when conditions are met.", "Powers tokens, decentralized apps, and automated escrow logic."),
        GlossaryTerm("Stablecoin", "Market", "A token designed to track a stable asset like the US dollar to reduce price swings.", "Helpful as a unit of account, though issuer reserve risk remains."),
        GlossaryTerm("VDA", "Tax & Policy", "Virtual Digital Asset—India's statutory umbrella term for cryptocurrencies, tokens, and NFTs.", "Defined in India's Income Tax Act to establish tax classification."),
        GlossaryTerm("Volatility", "Market", "The degree to which an asset's price swings up and down over a given timeframe.", "Crypto markets are historically more volatile than broad stock indices.")
    )

    val indiaRegulatoryCards: List<RegulatoryCard> = listOf(
        RegulatoryCard(
            title = "Status in India: Not Legal Tender",
            tag = "Policy Basics",
            summary = "Private cryptocurrencies are not banned from being studied or held, but they are NOT recognized as legal tender in India.",
            keyPoints = listOf(
                "Only RBI-issued currency (including the e-Rupee CBDC) is legal tender.",
                "Merchants and banks are not obligated to accept private crypto tokens.",
                "CoinPath strictly provides education and simulation—zero real-money trading."
            )
        ),
        RegulatoryCard(
            title = "VDA Tax Framework (Overview)",
            tag = "Section 115BBH",
            summary = "India classifies cryptocurrencies and NFTs as Virtual Digital Assets (VDAs) with distinct tax rules introduced in 2022.",
            keyPoints = listOf(
                "Gains from VDA transfers are generally taxed at a flat 30% rate (plus applicable surcharge and 4% cess).",
                "Deductions are generally limited to the cost of acquisition—other expenses are typically not allowed.",
                "Losses from one VDA generally cannot be set off against gains from another VDA or carried forward."
            )
        ),
        RegulatoryCard(
            title = "1% TDS Reporting Trail",
            tag = "Section 194S",
            summary = "Applicable VDA transfers attract 1% Tax Deducted at Source (TDS) above prescribed annual thresholds.",
            keyPoints = listOf(
                "TDS is designed for transaction tracking and transparency rather than a separate permanent tax.",
                "It is generally reflected against PAN records and reconciled when filing annual returns."
            )
        ),
        RegulatoryCard(
            title = "Compliance & AML Safeguards",
            tag = "FIU-IND / PMLA",
            summary = "Service providers serving Indian users fall under Prevention of Money Laundering Act (PMLA) obligations.",
            keyPoints = listOf(
                "Compliant platforms register as reporting entities with FIU-IND and enforce KYC verification.",
                "Be cautious of unregistered offshore apps promising unrealistic returns or 'tax-free' shortcuts."
            )
        )
    )

    val glossaryCategories = listOf("All", "Core", "Security", "Market", "Tax & Policy")
    val newsCategories = listOf("All", "Bitcoin", "Ethereum", "Policy", "DeFi", "Market", "Saved")
}
