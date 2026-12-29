package com.example.data.content

data class SarkariScheme(
    val id: String,
    val title: String,
    val shortTag: String,
    val category: String,
    val isNew: Boolean,
    val summary: String,
    val eligibility: String,
    val highlights: List<String>,
    val portalLabel: String,
    val officialUrl: String
)

object SarkariSchemesContent {

    val categories = listOf("All", "New", "Savings", "Pension", "Education", "Energy", "Inclusion")

    val schemes: List<SarkariScheme> = listOf(
        SarkariScheme(
            id = "pm_vidyalaxmi",
            title = "PM Vidyalaxmi Scheme",
            shortTag = "Higher Education",
            category = "Education",
            isNew = true,
            summary = "Collateral-free, guarantor-free education loans for meritorious students admitted to designated Quality Higher Education Institutions (QHEIs).",
            eligibility = "Merit-based admission to eligible QHEIs in India; enhanced interest subvention based on family income slabs.",
            highlights = listOf(
                "75% government credit guarantee on eligible loans up to ₹7.5 lakh.",
                "3% interest subvention during moratorium on loans up to ₹10 lakh for annual family income up to ₹8 lakh.",
                "Unified online application flow connecting students directly with participating banks."
            ),
            portalLabel = "pmvidyalaxmi.co.in",
            officialUrl = "https://www.pmvidyalaxmi.co.in"
        ),
        SarkariScheme(
            id = "nps_vatsalya",
            title = "NPS Vatsalya",
            shortTag = "Minor Pension",
            category = "Pension",
            isNew = true,
            summary = "A long-term savings and pension account under PFRDA enabling parents or guardians to start investing early for a minor child's future.",
            eligibility = "Open to Indian minors below 18 years of age, operated by a parent or legal guardian.",
            highlights = listOf(
                "Regulated under the National Pension System (NPS) architecture managed by PFRDA.",
                "Long compounding horizon starting in childhood.",
                "Converts seamlessly into a regular NPS Tier-1 account when the child turns 18."
            ),
            portalLabel = "npstrust.org.in",
            officialUrl = "https://www.npstrust.org.in"
        ),
        SarkariScheme(
            id = "pm_surya_ghar",
            title = "PM Surya Ghar: Muft Bijli Yojana",
            shortTag = "Rooftop Solar",
            category = "Energy",
            isNew = true,
            summary = "Central rooftop solar scheme helping residential households reduce electricity bills through capital subsidies and net metering.",
            eligibility = "Indian residential homeowners with a valid grid electricity connection and suitable rooftop space.",
            highlights = listOf(
                "Targets up to 300 units of free electricity per month for participating homes.",
                "Subsidy support covering up to 60% of benchmark cost for 2 kW systems and 40% for additional capacity up to 3 kW.",
                "Direct online registration, vendor selection, and subsidy tracking."
            ),
            portalLabel = "pmsuryaghar.gov.in",
            officialUrl = "https://pmsuryaghar.gov.in"
        ),
        SarkariScheme(
            id = "myscheme_portal",
            title = "myScheme National Portal",
            shortTag = "Scheme Finder",
            category = "Inclusion",
            isNew = true,
            summary = "India's unified government discovery platform matching citizens with relevant Central and State welfare schemes.",
            eligibility = "Open to all Indian residents—enter age, state, income, and occupation to check matching schemes.",
            highlights = listOf(
                "Covers education, healthcare, agriculture, housing, banking, and business support.",
                "Shows required documents, eligibility checklist, and direct official links.",
                "Helps avoid unverified third-party portals and misinformation."
            ),
            portalLabel = "myscheme.gov.in",
            officialUrl = "https://www.myscheme.gov.in"
        ),
        SarkariScheme(
            id = "ppf",
            title = "Public Provident Fund (PPF)",
            shortTag = "Tax-Saving",
            category = "Savings",
            isNew = false,
            summary = "A sovereign-backed 15-year long-term savings scheme available through India Post and authorized banks.",
            eligibility = "Resident Indian individuals (one account per individual); guardians can open for a minor.",
            highlights = listOf(
                "15-year lock-in period with extension options in 5-year blocks.",
                "Government-notified interest rates reviewed quarterly by the Ministry of Finance.",
                "Traditional tax-exempt status under applicable old-regime rules—verify current Finance Act norms."
            ),
            portalLabel = "nsiindia.gov.in",
            officialUrl = "https://www.nsiindia.gov.in"
        ),
        SarkariScheme(
            id = "ssy",
            title = "Sukanya Samriddhi Yojana (SSY)",
            shortTag = "Girl Child Savings",
            category = "Savings",
            isNew = false,
            summary = "Small savings scheme designed to build an education and future corpus for a girl child.",
            eligibility = "Opened by parents or legal guardians for a girl child aged below 10 years.",
            highlights = listOf(
                "Offers among the higher government-backed small savings interest rates.",
                "Partial withdrawal permitted after age 18 for higher education purposes.",
                "Accessible at India Post offices and authorized commercial banks."
            ),
            portalLabel = "nsiindia.gov.in",
            officialUrl = "https://www.nsiindia.gov.in"
        ),
        SarkariScheme(
            id = "nps_regular",
            title = "National Pension System (NPS)",
            shortTag = "Retirement",
            category = "Pension",
            isNew = false,
            summary = "Voluntary, market-linked long-term retirement savings scheme regulated by PFRDA.",
            eligibility = "Indian citizens aged 18–70 years (resident or NRI) complying with KYC norms.",
            highlights = listOf(
                "Low-cost pension fund management across equity, corporate bond, and government securities.",
                "Portable across jobs and locations via Permanent Retirement Account Number (PRAN).",
                "Check latest exit, annuity, and tax deduction rules on the official portal."
            ),
            portalLabel = "npstrust.org.in",
            officialUrl = "https://www.npstrust.org.in"
        ),
        SarkariScheme(
            id = "apy",
            title = "Atal Pension Yojana (APY)",
            shortTag = "Guaranteed Pension",
            category = "Pension",
            isNew = false,
            summary = "Social security pension scheme encouraging regular retirement saving, particularly in the unorganized sector.",
            eligibility = "Indian citizens aged 18–40 years with a savings bank account (non-income-taxpayers under revised rules).",
            highlights = listOf(
                "Fixed monthly pension slabs between ₹1,000 and ₹5,000 after age 60.",
                "Auto-debit contributions from a linked bank account based on joining age.",
                "Includes spouse continuation and nominee corpus return rules."
            ),
            portalLabel = "financialservices.gov.in",
            officialUrl = "https://financialservices.gov.in"
        ),
        SarkariScheme(
            id = "pmjdy",
            title = "Pradhan Mantri Jan Dhan Yojana (PMJDY)",
            shortTag = "Banking Access",
            category = "Inclusion",
            isNew = false,
            summary = "Flagship national financial inclusion mission ensuring access to basic zero-balance savings accounts and formal financial services.",
            eligibility = "Any Indian citizen without an existing basic savings bank account.",
            highlights = listOf(
                "Zero minimum balance requirement with RuPay debit card access.",
                "Supports direct benefit transfers (DBT) for government subsidies.",
                "Gateways to micro-insurance, pension, and small overdraft facilities."
            ),
            portalLabel = "pmjdy.gov.in",
            officialUrl = "https://pmjdy.gov.in"
        )
    )
}
