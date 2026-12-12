package com.example.data

import androidx.annotation.DrawableRes
import com.example.R

data class DriverOption(
    val id: String,
    val subService: String,
    val driverName: String,
    val area: ServiceArea,
    val dailyPrice: Long,
    val experienceYears: Int,
    val rating: String,
    val whatsappPhone: String,
    val vehicleDetail: String
)

data class LabourTeamOption(
    val id: String,
    val subService: String,
    val teamName: String,
    val area: ServiceArea,
    val pricePerPersonPerDay: Long,
    val maxTeamSize: Int,
    val rating: String,
    val whatsappPhone: String,
    val specialty: String
)

data class AyyagaruProfile(
    val id: String,
    val name: String,
    @DrawableRes val photoRes: Int,
    val area: ServiceArea,
    val rating: String,
    val experienceYears: Int,
    val languages: String,
    val specialization: String,
    val whatsappPhone: String,
    val ritualFees: Map<String, Long>,
    val availableDates: List<String>
)

data class ElectricianOption(
    val id: String,
    val subService: String,
    val electricianName: String,
    val area: ServiceArea,
    val visitFee: Long,
    val experienceYears: Int,
    val rating: String,
    val whatsappPhone: String,
    val specialty: String
)

data class ConstructionWorkerOption(
    val id: String,
    val subService: String,
    val providerName: String,
    val area: ServiceArea,
    val dailyWage: Long,
    val pricePerSqFt: Long,
    val experienceYears: Int,
    val rating: String,
    val whatsappPhone: String,
    val specialty: String,
    val portfolioDescription: String
)

object ServiceCatalog {
    val driverTypes = listOf(
        "Car Driver",
        "Truck Driver",
        "Auto Driver",
        "JCB Driver"
    )

    val driverDefaultPrices = mapOf(
        "Car Driver" to 800L,
        "Truck Driver" to 1200L,
        "Auto Driver" to 600L,
        "JCB Driver" to 1500L
    )

    val drivers = listOf(
        DriverOption(
            id = "drv_1",
            subService = "Car Driver",
            driverName = "Ramesh Goud",
            area = ServiceArea.KOTHAGUDEM,
            dailyPrice = 800L,
            experienceYears = 9,
            rating = "4.9",
            whatsappPhone = "919848011223",
            vehicleDetail = "Sedan, SUV & Outstation"
        ),
        DriverOption(
            id = "drv_2",
            subService = "Car Driver",
            driverName = "Mahesh Babu K",
            area = ServiceArea.BHADRACHALAM,
            dailyPrice = 850L,
            experienceYears = 7,
            rating = "4.8",
            whatsappPhone = "919848011224",
            vehicleDetail = "Innova, Dzire & Temple Trips"
        ),
        DriverOption(
            id = "drv_3",
            subService = "Truck Driver",
            driverName = "Srinivasulu Reddy",
            area = ServiceArea.PALONCHA,
            dailyPrice = 1200L,
            experienceYears = 12,
            rating = "4.9",
            whatsappPhone = "919848011225",
            vehicleDetail = "Heavy Goods & Coal Tippers"
        ),
        DriverOption(
            id = "drv_4",
            subService = "Truck Driver",
            driverName = "Venkatesh Naik",
            area = ServiceArea.KOTHAGUDEM,
            dailyPrice = 1250L,
            experienceYears = 10,
            rating = "4.7",
            whatsappPhone = "919848011226",
            vehicleDetail = "12-Wheeler & Mini Lorry"
        ),
        DriverOption(
            id = "drv_5",
            subService = "Auto Driver",
            driverName = "Prasad Rao",
            area = ServiceArea.BHADRACHALAM,
            dailyPrice = 600L,
            experienceYears = 8,
            rating = "4.8",
            whatsappPhone = "919848011227",
            vehicleDetail = "Town Local & Goods Auto"
        ),
        DriverOption(
            id = "drv_6",
            subService = "Auto Driver",
            driverName = "Nageswara Rao",
            area = ServiceArea.PALONCHA,
            dailyPrice = 600L,
            experienceYears = 6,
            rating = "4.7",
            whatsappPhone = "919848011228",
            vehicleDetail = "Passenger & Market Trips"
        ),
        DriverOption(
            id = "drv_7",
            subService = "JCB Driver",
            driverName = "Kiran Kumar B",
            area = ServiceArea.KOTHAGUDEM,
            dailyPrice = 1500L,
            experienceYears = 11,
            rating = "4.9",
            whatsappPhone = "919848011229",
            vehicleDetail = "Excavation & Site Levelling"
        ),
        DriverOption(
            id = "drv_8",
            subService = "JCB Driver",
            driverName = "Suresh Yadav",
            area = ServiceArea.PALONCHA,
            dailyPrice = 1550L,
            experienceYears = 9,
            rating = "4.8",
            whatsappPhone = "919848011230",
            vehicleDetail = "Trenching & Earthworks"
        )
    )

    val labourTypes = listOf(
        "Construction Labour",
        "Farm Labour",
        "Loading Labour",
        "House Shifting"
    )

    val labourTeams = listOf(
        LabourTeamOption(
            id = "lab_1",
            subService = "Construction Labour",
            teamName = "Sri Sai Civil Mestri Team",
            area = ServiceArea.KOTHAGUDEM,
            pricePerPersonPerDay = 650L,
            maxTeamSize = 25,
            rating = "4.9",
            whatsappPhone = "919848022331",
            specialty = "Centering, Masonry & Concrete"
        ),
        LabourTeamOption(
            id = "lab_2",
            subService = "Construction Labour",
            teamName = "Godavari Builders Crew",
            area = ServiceArea.BHADRACHALAM,
            pricePerPersonPerDay = 650L,
            maxTeamSize = 20,
            rating = "4.8",
            whatsappPhone = "919848022332",
            specialty = "Brickwork, Plastering & Helper"
        ),
        LabourTeamOption(
            id = "lab_3",
            subService = "Farm Labour",
            teamName = "Haritha Rythu Sangham",
            area = ServiceArea.PALONCHA,
            pricePerPersonPerDay = 550L,
            maxTeamSize = 30,
            rating = "4.8",
            whatsappPhone = "919848022333",
            specialty = "Paddy, Cotton & Harvest Work"
        ),
        LabourTeamOption(
            id = "lab_4",
            subService = "Farm Labour",
            teamName = "Bhadradri Agri Workers",
            area = ServiceArea.BHADRACHALAM,
            pricePerPersonPerDay = 550L,
            maxTeamSize = 25,
            rating = "4.7",
            whatsappPhone = "919848022334",
            specialty = "Weeding, Plantation & Clearing"
        ),
        LabourTeamOption(
            id = "lab_5",
            subService = "Loading Labour",
            teamName = "Singareni Hamali Group",
            area = ServiceArea.KOTHAGUDEM,
            pricePerPersonPerDay = 700L,
            maxTeamSize = 18,
            rating = "4.9",
            whatsappPhone = "919848022335",
            specialty = "Cement, Timber & Lorry Unload"
        ),
        LabourTeamOption(
            id = "lab_6",
            subService = "Loading Labour",
            teamName = "KTPS Freight Helpers",
            area = ServiceArea.PALONCHA,
            pricePerPersonPerDay = 700L,
            maxTeamSize = 16,
            rating = "4.8",
            whatsappPhone = "919848022336",
            specialty = "Warehouse & Heavy Goods"
        ),
        LabourTeamOption(
            id = "lab_7",
            subService = "House Shifting",
            teamName = "Seva Safe Movers Team",
            area = ServiceArea.KOTHAGUDEM,
            pricePerPersonPerDay = 800L,
            maxTeamSize = 12,
            rating = "4.9",
            whatsappPhone = "919848022337",
            specialty = "Packing, Appliance & Furniture"
        ),
        LabourTeamOption(
            id = "lab_8",
            subService = "House Shifting",
            teamName = "Rama Residency Packers",
            area = ServiceArea.BHADRACHALAM,
            pricePerPersonPerDay = 800L,
            maxTeamSize = 10,
            rating = "4.8",
            whatsappPhone = "919848022338",
            specialty = "Careful Home & Office Shifting"
        )
    )

    val ayyagaruRituals = listOf(
        "Pelli",
        "Gruha Pravesam",
        "Satyanarayana Vratam",
        "Pooja"
    )

    val ayyagaruList = listOf(
        AyyagaruProfile(
            id = "ayy_1",
            name = "Sri Venkateswara Sharma",
            photoRes = R.drawable.img_purohit_sharma,
            area = ServiceArea.BHADRACHALAM,
            rating = "4.9",
            experienceYears = 18,
            languages = "Telugu, Sanskrit",
            specialization = "Smarta & Pancharatra Agama",
            whatsappPhone = "919848033441",
            ritualFees = mapOf(
                "Pelli" to 7500L,
                "Gruha Pravesam" to 3500L,
                "Satyanarayana Vratam" to 2100L,
                "Pooja" to 1116L
            ),
            availableDates = listOf("04 Dec 2026", "06 Dec 2026", "09 Dec 2026", "13 Dec 2026")
        ),
        AyyagaruProfile(
            id = "ayy_2",
            name = "Pandit Suryanarayana Sastry",
            photoRes = R.drawable.img_purohit_sastry,
            area = ServiceArea.KOTHAGUDEM,
            rating = "5.0",
            experienceYears = 25,
            languages = "Telugu, Sanskrit",
            specialization = "Krishna Yajurveda & Muhurtam",
            whatsappPhone = "919848033442",
            ritualFees = mapOf(
                "Pelli" to 8500L,
                "Gruha Pravesam" to 4000L,
                "Satyanarayana Vratam" to 2500L,
                "Pooja" to 1500L
            ),
            availableDates = listOf("05 Dec 2026", "08 Dec 2026", "11 Dec 2026", "15 Dec 2026")
        ),
        AyyagaruProfile(
            id = "ayy_3",
            name = "Sri Ramakrishna Acharya",
            photoRes = R.drawable.img_purohit_acharya,
            area = ServiceArea.PALONCHA,
            rating = "4.9",
            experienceYears = 14,
            languages = "Telugu, Sanskrit",
            specialization = "Vastu Homam & Vratams",
            whatsappPhone = "919848033443",
            ritualFees = mapOf(
                "Pelli" to 7000L,
                "Gruha Pravesam" to 3200L,
                "Satyanarayana Vratam" to 1800L,
                "Pooja" to 1116L
            ),
            availableDates = listOf("04 Dec 2026", "07 Dec 2026", "10 Dec 2026", "14 Dec 2026")
        )
    )

    val electricianTypes = listOf(
        "House Wiring",
        "Fan & Light Repair",
        "Inverter & UPS Service",
        "MCB & Distribution Box"
    )

    val electricians = listOf(
        ElectricianOption(
            id = "elec_1",
            subService = "House Wiring",
            electricianName = "B. Narayana Swamy",
            area = ServiceArea.KOTHAGUDEM,
            visitFee = 500L,
            experienceYears = 12,
            rating = "4.9",
            whatsappPhone = "919848044551",
            specialty = "Full Residential Wiring & Earthing"
        ),
        ElectricianOption(
            id = "elec_2",
            subService = "House Wiring",
            electricianName = "P. Venkanna",
            area = ServiceArea.BHADRACHALAM,
            visitFee = 550L,
            experienceYears = 10,
            rating = "4.8",
            whatsappPhone = "919848044552",
            specialty = "Commercial & Home Wiring"
        ),
        ElectricianOption(
            id = "elec_3",
            subService = "Fan & Light Repair",
            electricianName = "Sk. Khaja",
            area = ServiceArea.KOTHAGUDEM,
            visitFee = 300L,
            experienceYears = 8,
            rating = "4.9",
            whatsappPhone = "919848044553",
            specialty = "Ceiling Fans, Chandeliers & LED Fixtures"
        ),
        ElectricianOption(
            id = "elec_4",
            subService = "Fan & Light Repair",
            electricianName = "M. Ramesh",
            area = ServiceArea.PALONCHA,
            visitFee = 300L,
            experienceYears = 7,
            rating = "4.7",
            whatsappPhone = "919848044554",
            specialty = "Fan Winding & Inverter Bulbs"
        ),
        ElectricianOption(
            id = "elec_5",
            subService = "Inverter & UPS Service",
            electricianName = "Ch. Satish Kumar",
            area = ServiceArea.BHADRACHALAM,
            visitFee = 400L,
            experienceYears = 9,
            rating = "4.8",
            whatsappPhone = "919848044555",
            specialty = "Exide, Luminous & Microtek UPS Repair"
        ),
        ElectricianOption(
            id = "elec_6",
            subService = "Inverter & UPS Service",
            electricianName = "D. Praveen",
            area = ServiceArea.PALONCHA,
            visitFee = 400L,
            experienceYears = 11,
            rating = "4.9",
            whatsappPhone = "919848044556",
            specialty = "Battery Water Top-up & Board Repair"
        ),
        ElectricianOption(
            id = "elec_7",
            subService = "MCB & Distribution Box",
            electricianName = "G. Mallesh",
            area = ServiceArea.KOTHAGUDEM,
            visitFee = 450L,
            experienceYears = 15,
            rating = "5.0",
            whatsappPhone = "919848044557",
            specialty = "DB Overload, ELCB & Tripping Fixes"
        ),
        ElectricianOption(
            id = "elec_8",
            subService = "MCB & Distribution Box",
            electricianName = "Y. Srinivas Rao",
            area = ServiceArea.PALONCHA,
            visitFee = 450L,
            experienceYears = 10,
            rating = "4.8",
            whatsappPhone = "919848044558",
            specialty = "Safety Breakers & Short-Circuit Repair"
        )
    )

    val constructionTypes = listOf(
        "Building Construction Labour",
        "Mason / మేస్త్రీలు",
        "Painting Workers",
        "Steel Workers",
        "Shuttering / Centering Workers",
        "Tiles and Marble Workers",
        "Welding Workers",
        "Plumbing Workers",
        "Electrical Workers",
        "Carpenter Workers",
        "Roofing Workers",
        "JCB and Excavator Operators",
        "Full Construction Labour Team",
        "Building Contractors"
    )

    val constructionWorkers = listOf(
        ConstructionWorkerOption(
            id = "cons_1",
            subService = "Mason / మేస్త్రీలు",
            providerName = "K. Mallikarjun Mestri",
            area = ServiceArea.KOTHAGUDEM,
            dailyWage = 900L,
            pricePerSqFt = 45L,
            experienceYears = 22,
            rating = "4.9",
            whatsappPhone = "919848055661",
            specialty = "Expert RCC, Brickwork & Plastering",
            portfolioDescription = "Completed 50+ duplex houses and commercial complexes in Kothagudem."
        ),
        ConstructionWorkerOption(
            id = "cons_2",
            subService = "Building Contractors",
            providerName = "Sri Bhadradri Builders & Developers",
            area = ServiceArea.BHADRACHALAM,
            dailyWage = 1500L,
            pricePerSqFt = 1850L,
            experienceYears = 18,
            rating = "4.9",
            whatsappPhone = "919848055662",
            specialty = "Turnkey Villa & Commercial Construction",
            portfolioDescription = "End-to-end material, labour, architecture & approvals."
        ),
        ConstructionWorkerOption(
            id = "cons_3",
            subService = "Painting Workers",
            providerName = "Royal Painters & Putty Crew",
            area = ServiceArea.PALONCHA,
            dailyWage = 700L,
            pricePerSqFt = 18L,
            experienceYears = 12,
            rating = "4.8",
            whatsappPhone = "919848055663",
            specialty = "Asian Paints Royale, Texture & Waterproofing",
            portfolioDescription = "Specialized in premium interior and exterior elevation painting."
        ),
        ConstructionWorkerOption(
            id = "cons_4",
            subService = "Tiles and Marble Workers",
            providerName = "Sai Granite & Tile Fixing Experts",
            area = ServiceArea.KOTHAGUDEM,
            dailyWage = 850L,
            pricePerSqFt = 35L,
            experienceYears = 15,
            rating = "4.9",
            whatsappPhone = "919848055664",
            specialty = "Vitrified Tiles, Italian Marble & Granite Steps",
            portfolioDescription = "Laser-leveled flawless flooring and wall cladding."
        ),
        ConstructionWorkerOption(
            id = "cons_5",
            subService = "Full Construction Labour Team",
            providerName = "Singareni United Labour Brigade",
            area = ServiceArea.PALONCHA,
            dailyWage = 650L,
            pricePerSqFt = 380L,
            experienceYears = 20,
            rating = "5.0",
            whatsappPhone = "919848055665",
            specialty = "35-Member Strong Skilled & Unskilled Crew",
            portfolioDescription = "Rapid mobilization for large structural works."
        ),
        ConstructionWorkerOption(
            id = "cons_6",
            subService = "Plumbing Workers",
            providerName = "Modern Pipe & Sanitary Solutions",
            area = ServiceArea.BHADRACHALAM,
            dailyWage = 750L,
            pricePerSqFt = 25L,
            experienceYears = 14,
            rating = "4.8",
            whatsappPhone = "919848055666",
            specialty = "Supreme PVC/CPVC concealed piping & Bath fittings",
            portfolioDescription = "Leak-proof pressure tested bathroom and kitchen plumbing."
        )
    )
}
