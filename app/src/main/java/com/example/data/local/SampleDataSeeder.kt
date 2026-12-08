package com.example.data.local

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object SampleDataSeeder {
    suspend fun seedIfEmpty(dao: SakshamDao) = withContext(Dispatchers.IO) {
        if (dao.countUsers() > 0) return@withContext

        val now = System.currentTimeMillis()
        val dayMs = 86_400_000L

        // 1. Centers (3 community centers)
        val centers = listOf(
            CenterEntity(
                id = "ctr-amd",
                name = "Navrangpura Seva Kendra [Sample]",
                city = "Ahmedabad",
                district = "Ahmedabad",
                state = "Gujarat",
                address = "Near Municipal School No. 4, Navrangpura, Ahmedabad",
                capacity = 120,
                managerUserId = "usr-mgr-1",
                contactPhone = "9800001001"
            ),
            CenterEntity(
                id = "ctr-srt",
                name = "Udhna Asha Learning Hub [Sample]",
                city = "Surat",
                district = "Surat",
                state = "Gujarat",
                address = "Plot 12, Udhna Road, Surat",
                capacity = 95,
                managerUserId = "usr-mgr-2",
                contactPhone = "9800001002"
            ),
            CenterEntity(
                id = "ctr-vdr",
                name = "Gotri Pragati Center [Sample]",
                city = "Vadodara",
                district = "Vadodara",
                state = "Gujarat",
                address = "Gotri Ward Office Lane, Vadodara",
                capacity = 80,
                managerUserId = "usr-mgr-1",
                contactPhone = "9800001003"
            )
        )
        dao.insertCenters(centers)

        // 2. Users across all 8 roles
        val adultUsers = listOf(
            UserEntity("usr-adult-1", "Asha Solanki [Sample]", "9810000001", "1234", UserRole.ADULT_LEARNER.name, "gu", "ctr-amd"),
            UserEntity("usr-adult-2", "Ramesh Parmar [Sample]", "9810000002", "1234", UserRole.ADULT_LEARNER.name, "hi", "ctr-amd"),
            UserEntity("usr-adult-3", "Kavita Rathod [Sample]", "9810000003", "1234", UserRole.ADULT_LEARNER.name, "gu", "ctr-srt"),
            UserEntity("usr-adult-4", "Suresh Makwana [Sample]", "9810000004", "1234", UserRole.ADULT_LEARNER.name, "hi", "ctr-srt"),
            UserEntity("usr-adult-5", "Meena Vaghela [Sample]", "9810000005", "1234", UserRole.ADULT_LEARNER.name, "gu", "ctr-vdr"),
            UserEntity("usr-adult-6", "Vikram Gohil [Sample]", "9810000006", "1234", UserRole.ADULT_LEARNER.name, "en", "ctr-amd"),
            UserEntity("usr-adult-7", "Geeta Chauhan [Sample]", "9810000007", "1234", UserRole.ADULT_LEARNER.name, "gu", "ctr-srt"),
            UserEntity("usr-adult-8", "Rajesh Tadvi [Sample]", "9810000008", "1234", UserRole.ADULT_LEARNER.name, "hi", "ctr-vdr"),
            UserEntity("usr-adult-9", "Sunita Vasava [Sample]", "9810000009", "1234", UserRole.ADULT_LEARNER.name, "gu", "ctr-amd"),
            UserEntity("usr-adult-10", "Manoj Chauhan [Sample]", "9810000010", "1234", UserRole.ADULT_LEARNER.name, "hi", "ctr-vdr")
        )

        val childUsers = listOf(
            UserEntity("usr-child-1", "Aarav Solanki [Sample]", "9820000001", "1234", UserRole.CHILD_LEARNER.name, "gu", "ctr-amd"),
            UserEntity("usr-child-2", "Diya Parmar [Sample]", "9820000002", "1234", UserRole.CHILD_LEARNER.name, "hi", "ctr-amd"),
            UserEntity("usr-child-3", "Vivaan Rathod [Sample]", "9820000003", "1234", UserRole.CHILD_LEARNER.name, "gu", "ctr-srt"),
            UserEntity("usr-child-4", "Ananya Makwana [Sample]", "9820000004", "1234", UserRole.CHILD_LEARNER.name, "hi", "ctr-srt"),
            UserEntity("usr-child-5", "Kabir Vaghela [Sample]", "9820000005", "1234", UserRole.CHILD_LEARNER.name, "en", "ctr-vdr"),
            UserEntity("usr-child-6", "Pari Gohil [Sample]", "9820000006", "1234", UserRole.CHILD_LEARNER.name, "gu", "ctr-amd"),
            UserEntity("usr-child-7", "Ishaan Chauhan [Sample]", "9820000007", "1234", UserRole.CHILD_LEARNER.name, "gu", "ctr-srt"),
            UserEntity("usr-child-8", "Riya Tadvi [Sample]", "9820000008", "1234", UserRole.CHILD_LEARNER.name, "hi", "ctr-vdr"),
            UserEntity("usr-child-9", "Arjun Vasava [Sample]", "9820000009", "1234", UserRole.CHILD_LEARNER.name, "gu", "ctr-amd"),
            UserEntity("usr-child-10", "Tara Chauhan [Sample]", "9820000010", "1234", UserRole.CHILD_LEARNER.name, "en", "ctr-vdr")
        )

        val guardianUsers = listOf(
            UserEntity("usr-grd-1", "Lakshmi Solanki (Guardian) [Sample]", "9830000001", "1234", UserRole.PARENT_GUARDIAN.name, "gu", "ctr-amd"),
            UserEntity("usr-grd-2", "Mohan Parmar (Guardian) [Sample]", "9830000002", "1234", UserRole.PARENT_GUARDIAN.name, "hi", "ctr-srt"),
            UserEntity("usr-grd-3", "Rekha Vaghela (Guardian) [Sample]", "9830000003", "1234", UserRole.PARENT_GUARDIAN.name, "gu", "ctr-vdr")
        )

        val volunteerUsers = listOf(
            UserEntity("usr-vol-1", "Neha Patel (Volunteer) [Sample]", "9840000001", "1234", UserRole.VOLUNTEER.name, "gu", "ctr-amd"),
            UserEntity("usr-vol-2", "Karan Mehta (Volunteer) [Sample]", "9840000002", "1234", UserRole.VOLUNTEER.name, "hi", "ctr-amd"),
            UserEntity("usr-vol-3", "Pooja Shah (Volunteer) [Sample]", "9840000003", "1234", UserRole.VOLUNTEER.name, "gu", "ctr-srt"),
            UserEntity("usr-vol-4", "Amit Joshi (Volunteer) [Sample]", "9840000004", "1234", UserRole.VOLUNTEER.name, "en", "ctr-srt"),
            UserEntity("usr-vol-5", "Ritu Desai (Volunteer) [Sample]", "9840000005", "1234", UserRole.VOLUNTEER.name, "gu", "ctr-vdr")
        )

        val teacherUsers = listOf(
            UserEntity("usr-tch-1", "Prof. Savita Bhatt (Teacher) [Sample]", "9850000001", "1234", UserRole.TEACHER.name, "gu", "ctr-amd"),
            UserEntity("usr-tch-2", "Anil Verma (Teacher) [Sample]", "9850000002", "1234", UserRole.TEACHER.name, "hi", "ctr-srt"),
            UserEntity("usr-tch-3", "Meera Nair (Teacher) [Sample]", "9850000003", "1234", UserRole.TEACHER.name, "en", "ctr-vdr")
        )

        val trainerUsers = listOf(
            UserEntity("usr-trn-1", "Bhavna Tailor (Trainer) [Sample]", "9860000001", "1234", UserRole.SKILL_TRAINER.name, "gu", "ctr-amd"),
            UserEntity("usr-trn-2", "Harish Electrician (Trainer) [Sample]", "9860000002", "1234", UserRole.SKILL_TRAINER.name, "hi", "ctr-srt"),
            UserEntity("usr-trn-3", "Sonal Computer (Trainer) [Sample]", "9860000003", "1234", UserRole.SKILL_TRAINER.name, "en", "ctr-vdr")
        )

        val managerAndAdminUsers = listOf(
            UserEntity("usr-mgr-1", "Prakash Modi (Center Manager) [Sample]", "9870000001", "1234", UserRole.CENTER_MANAGER.name, "gu", "ctr-amd"),
            UserEntity("usr-mgr-2", "Seema Kulkarni (Center Manager) [Sample]", "9870000002", "1234", UserRole.CENTER_MANAGER.name, "hi", "ctr-srt"),
            UserEntity("usr-adm-1", "Dr. Nandini Trivedi (Super Admin) [Sample]", "9880000001", "1234", UserRole.SUPER_ADMIN.name, "en", null)
        )

        val allUsers = adultUsers + childUsers + guardianUsers + volunteerUsers + teacherUsers + trainerUsers + managerAndAdminUsers
        dao.insertUsers(allUsers)

        // 3. Learner Profiles (10 adults + 10 children)
        val adultProfiles = adultUsers.mapIndexed { idx, u ->
            val workPrefs = listOf("Tailoring", "Electrical", "Cooking", "Gardening", "Computer Basics")
            LearnerProfileEntity(
                id = "lp-a-${idx + 1}",
                userId = u.id,
                isChild = false,
                learningLevel = if (idx % 3 == 0) LearningLevel.INTERMEDIATE.name else LearningLevel.BEGINNER.name,
                literacyLevel = if (idx < 4) "Pre-literate (Audio Priority)" else "Basic Reader",
                accessibilityNeeds = if (idx % 2 == 0) "Large Text + Audio Read-Aloud" else "Audio Read-Aloud",
                preferredWorkType = workPrefs[idx % workPrefs.size],
                preferredIndoorOutdoor = if (idx % 4 == 3) "Outdoor" else "Indoor",
                dailyHoursAvailable = (idx % 3) + 1,
                workExperienceNotes = if (idx % 2 == 0) "Daily wage & helper experience" else "First-time formal learner",
                centerId = u.centerId,
                pointsEarned = 120 + idx * 35,
                streakDays = 2 + (idx % 5)
            )
        }
        val childProfiles = childUsers.mapIndexed { idx, u ->
            val levels = listOf(LearningLevel.BEGINNER.name, LearningLevel.INTERMEDIATE.name, LearningLevel.ADVANCED.name)
            LearnerProfileEntity(
                id = "lp-c-${idx + 1}",
                userId = u.id,
                isChild = true,
                learningLevel = levels[idx % 3],
                literacyLevel = "Age-Appropriate Foundational",
                accessibilityNeeds = "Friendly Voice & Visuals",
                centerId = u.centerId,
                pointsEarned = 90 + idx * 25,
                streakDays = 3 + (idx % 4)
            )
        }
        dao.insertLearnerProfiles(adultProfiles + childProfiles)

        // 4. Guardians, Links & Consents
        val guardians = listOf(
            GuardianEntity("grd-1", "usr-grd-1", "9830000001", "Mother"),
            GuardianEntity("grd-2", "usr-grd-2", "9830000002", "Father"),
            GuardianEntity("grd-3", "usr-grd-3", "9830000003", "Aunt / Guardian")
        )
        dao.insertGuardians(guardians)

        val links = childUsers.mapIndexed { idx, c ->
            val grdId = guardians[idx % guardians.size].id
            GuardianLearnerLinkEntity(
                id = "gll-${idx + 1}",
                guardianId = grdId,
                childLearnerId = c.id,
                relationship = if (idx % 2 == 0) "Mother" else "Father",
                isAuthorized = true
            )
        }
        dao.insertGuardianLinks(links)

        val consents = childUsers.mapIndexed { idx, c ->
            val grdId = guardians[idx % guardians.size].id
            ConsentRecordEntity(
                id = "cns-${idx + 1}",
                guardianId = grdId,
                childLearnerId = c.id,
                consentScope = "Child Education, Safe AI Kids Tutor & Guardian Progress Reporting (No Employment/Ads)",
                isGranted = true,
                notes = "Verified at Community Center with signed guardian consent"
            )
        }
        dao.insertConsentRecords(consents)

        // 5. Center memberships & Trainers & NGOs & Volunteers
        val memberships = allUsers.filter { it.centerId != null }.mapIndexed { idx, u ->
            CenterMembershipEntity("cm-${idx + 1}", u.centerId!!, u.id, u.role)
        }
        dao.insertCenterMemberships(memberships)

        dao.insertTrainers(
            listOf(
                TrainerEntity("trn-1", "usr-trn-1", "Tailoring & Stitching", "NSDC-TAIL-401 [Sample]", "ctr-amd"),
                TrainerEntity("trn-2", "usr-trn-2", "Electrical & Plumbing", "NSDC-ELEC-402 [Sample]", "ctr-srt"),
                TrainerEntity("trn-3", "usr-trn-3", "Computer Basics & Packaging", "NSDC-COMP-403 [Sample]", "ctr-vdr")
            )
        )

        dao.insertNgos(
            listOf(
                NgoEntity("ngo-1", "Udaan Literacy Trust [Sample]", "Adult Literacy & Women Livelihoods", "Ahmedabad & Surat", "Dr. Kavita Mehta", "9890001111", 2019),
                NgoEntity("ngo-2", "Bal Vikas Seva Sangh [Sample]", "Street-Connected Child Education", "Vadodara & Gujarat", "Sandeep Desai", "9890002222", 2021)
            )
        )

        dao.insertVolunteers(
            volunteerUsers.mapIndexed { idx, u ->
                VolunteerEntity(
                    id = "vol-${idx + 1}",
                    userId = u.id,
                    ngoId = if (idx % 2 == 0) "ngo-1" else "ngo-2",
                    assignedCenterId = u.centerId ?: "ctr-amd",
                    skills = listOf("Gujarati Reading Support", "Basic Math Help", "Digital Payments Coach", "Kids Storytelling", "Outreach & Referrals")[idx],
                    hoursContributed = 24 + idx * 8
                )
            }
        )

        // 6. 10 Educational Courses + 8 Vocational Courses = 18 Courses
        val courses = listOf(
            // Adult Basic Education (4)
            CourseEntity(
                id = "crs-guj-adult",
                titleEn = "Gujarati Alphabet & Everyday Reading",
                titleHi = "गुजराती अक्षर और दैनिक पठन",
                titleGu = "ગુજરાતી મૂળાક્ષરો અને રોજિંદું વાંચન",
                descriptionEn = "Learn Gujarati vowels, consonants, signboards, and everyday words at your own pace.",
                descriptionHi = "अपनी गति से गुजराती अक्षर, साइनबोर्ड और दैनिक शब्द पढ़ना सीखें।",
                descriptionGu = "તમારી ગતિએ ગુજરાતી સ્વર, વ્યંજન, બોર્ડ અને રોજિંદા શબ્દો વાંચતા શીખો.",
                learningObjectives = "Read bus numbers, shop signs, medicine labels, and simple notes.",
                audience = "ADULT",
                category = CourseCategory.BASIC_EDUCATION.name,
                level = LearningLevel.BEGINNER.name,
                durationHours = 12,
                isDownloadedOffline = true
            ),
            CourseEntity(
                id = "crs-hin-adult",
                titleEn = "Hindi Alphabet & Simple Sentences",
                titleHi = "हिन्दी वर्णमाला और सरल वाक्य",
                titleGu = "હિન્દી મૂળાક્ષરો અને સરળ વાક્યો",
                descriptionEn = "Step-by-step Hindi reading and writing for daily communication and forms.",
                descriptionHi = "दैनिक बातचीत और फॉर्म भरने के लिए आसान हिन्दी पढ़ना-लिखना सीखें।",
                descriptionGu = "રોજિંદા ઉપયોગ માટે સરળ હિન્દી વાંચતા અને લખતા શીખો.",
                learningObjectives = "Recognize Hindi letters and write your name and short sentences.",
                audience = "ADULT",
                category = CourseCategory.BASIC_EDUCATION.name,
                level = LearningLevel.BEGINNER.name,
                durationHours = 12,
                isDownloadedOffline = true
            ),
            CourseEntity(
                id = "crs-eng-adult",
                titleEn = "Basic English for Work & Daily Life",
                titleHi = "काम और दैनिक जीवन के लिए बेसिक इंग्लिश",
                titleGu = "કામ અને રોજિંદા જીવન માટે સરળ અંગ્રેજી",
                descriptionEn = "Essential English greetings, numbers, safety signs, and polite workplace phrases.",
                descriptionHi = "ज़रूरी अंग्रेजी अभिवादन, संख्याएँ, सुरक्षा संकेत और कार्यस्थल वाक्य।",
                descriptionGu = "જરૂરી અંગ્રેજી શુભેચ્છાઓ, અંકો અને સુરક્ષા ચિહ્નો શીખો.",
                learningObjectives = "Understand common English labels and speak polite greetings confidently.",
                audience = "ADULT",
                category = CourseCategory.BASIC_EDUCATION.name,
                level = LearningLevel.BEGINNER.name,
                durationHours = 10
            ),
            CourseEntity(
                id = "crs-math-adult",
                titleEn = "Everyday Math & Counting Money",
                titleHi = "दैनिक गणित और पैसे गिनना",
                titleGu = "રોજિંદું ગણિત અને પૈસાની ગણતરી",
                descriptionEn = "Practical addition, subtraction, multiplication, division, and counting Indian rupees accurately.",
                descriptionHi = "जोड़, घटाव, गुणा, भाग और भारतीय रुपये सही से गिनने का अभ्यास।",
                descriptionGu = "સરવાળા, બાદબાકી, ગુણાકાર, ભાગાકાર અને રૂપિયા ગણવાની સરળ રીત.",
                learningObjectives = "Count notes/coins, verify change, and calculate daily wages.",
                audience = "ADULT",
                category = CourseCategory.BASIC_EDUCATION.name,
                level = LearningLevel.BEGINNER.name,
                durationHours = 14,
                isDownloadedOffline = true
            ),
            // Adult Digital & Financial Literacy (2)
            CourseEntity(
                id = "crs-dig-adult",
                titleEn = "Smartphone, Internet & Fraud Safety",
                titleHi = "स्मार्टफोन, इंटरनेट और फ्रॉड से सुरक्षा",
                titleGu = "સ્માર્ટફોન, ઇન્ટરનેટ અને ઓનલાઈન સુરક્ષા",
                descriptionEn = "Learn calling, messaging, safe internet browsing, UPI payments, and spotting scams.",
                descriptionHi = "कॉल करना, मैसेज भेजना, सुरक्षित UPI भुगतान और ठगी से बचाव सीखें।",
                descriptionGu = "ફોન કોલ, મેસેજ, સુરક્ષિત UPI પેમેન્ટ અને છેતરપિંડીથી બચતા શીખો.",
                learningObjectives = "Never share OTP/PIN and use smartphone tools safely.",
                audience = "ADULT",
                category = CourseCategory.DIGITAL_LITERACY.name,
                level = LearningLevel.BEGINNER.name,
                durationHours = 8
            ),
            CourseEntity(
                id = "crs-fin-adult",
                titleEn = "Saving Money, Wages & Basic Banking",
                titleHi = "बचत, मजदूरी और बुनियादी बैंकिंग",
                titleGu = "બચત, મજૂરી અને બેંકિંગની સમજ",
                descriptionEn = "Track household income vs expenses, understand fair wages, and use bank passbooks.",
                descriptionHi = "आय और खर्च का हिसाब, सही मजदूरी की समझ और बैंक खाते का उपयोग।",
                descriptionGu = "આવક-ખર્ચનો હિસાબ, યોગ્ય વેતનની સમજ અને બેંક પાસબુકનો ઉપયોગ.",
                learningObjectives = "Build a weekly savings plan and read bank deposit receipts.",
                audience = "ADULT",
                category = CourseCategory.FINANCIAL_LITERACY.name,
                level = LearningLevel.INTERMEDIATE.name,
                durationHours = 8
            ),
            // Children's Educational Courses (4)
            CourseEntity(
                id = "crs-kids-guj",
                titleEn = "Fun Gujarati Letters & Rhymes",
                titleHi = "मज़ेदार गुजराती अक्षर और गीत",
                titleGu = "મજેદાર ગુજરાતી કક્કો અને બાળગીતો",
                descriptionEn = "Colorful stories, Gujarati letters, and joyful reading games for children.",
                descriptionHi = "बच्चों के लिए रंगीन कहानियाँ, गुजराती अक्षर और मज़ेदार खेल।",
                descriptionGu = "બાળકો માટે રંગીન વાર્તાઓ, ગુજરાતી મૂળાક્ષરો અને રમતા-રમતા વાંચન.",
                learningObjectives = "Identify Gujarati letters and enjoy short moral stories.",
                audience = "CHILD",
                category = CourseCategory.KIDS_FOUNDATION.name,
                level = LearningLevel.BEGINNER.name,
                durationHours = 10,
                isDownloadedOffline = true
            ),
            CourseEntity(
                id = "crs-kids-hin",
                titleEn = "Hindi Stories & Reading Magic",
                titleHi = "हिन्दी कहानियाँ और पठन जादू",
                titleGu = "હિન્દી વાર્તાઓ અને વાંચન જાદુ",
                descriptionEn = "Interactive Hindi phonics, reading comprehension, and creative story time.",
                descriptionHi = "इंटरैक्टिव हिन्दी स्वर-व्यंजन, पढ़ना और रचनात्मक कहानियाँ।",
                descriptionGu = "બાળકો માટે સરળ હિન્દી શબ્દો અને વાર્તાઓ.",
                learningObjectives = "Read short Hindi paragraphs with confidence.",
                audience = "CHILD",
                category = CourseCategory.KIDS_STORIES.name,
                level = LearningLevel.INTERMEDIATE.name,
                durationHours = 10
            ),
            CourseEntity(
                id = "crs-kids-math",
                titleEn = "Happy Numbers, Shapes & Science",
                titleHi = "खेल-खेल में गणित और विज्ञान",
                titleGu = "રમત સાથે ગણિત, આકારો અને વિજ્ઞાન",
                descriptionEn = "Count stars, solve puzzles, and discover water, plants, and sky science.",
                descriptionHi = "तारे गिनें, पहेलियाँ सुलझाएं और पौधों व आकाश का विज्ञान जानें।",
                descriptionGu = "તારા ગણો, કોયડા ઉકેલો અને છોડ, પાણી તથા આકાશ વિશે જાણો.",
                learningObjectives = "Master basic arithmetic and everyday science curiosity.",
                audience = "CHILD",
                category = CourseCategory.KIDS_FOUNDATION.name,
                level = LearningLevel.BEGINNER.name,
                durationHours = 12,
                isDownloadedOffline = true
            ),
            CourseEntity(
                id = "crs-kids-eng",
                titleEn = "English Words, GK & Digital Safety",
                titleHi = "अंग्रेजी शब्द, सामान्य ज्ञान और सुरक्षित इंटरनेट",
                titleGu = "અંગ્રેજી શબ્દો, સામાન્ય જ્ઞાન અને ડિજિટલ સુરક્ષા",
                descriptionEn = "Friendly English vocabulary, India general knowledge, and safe tablet habits.",
                descriptionHi = "आसान अंग्रेजी शब्द, सामान्य ज्ञान और बच्चों के लिए सुरक्षित डिजिटल आदतें।",
                descriptionGu = "સરળ અંગ્રેજી શબ્દો, સામાન્ય જ્ઞાન અને બાળકો માટે સુરક્ષિત ટેબ્લેટ ટેવો.",
                learningObjectives = "Build vocabulary and always ask a guardian before online sharing.",
                audience = "CHILD",
                category = CourseCategory.KIDS_CREATIVITY.name,
                level = LearningLevel.ADVANCED.name,
                durationHours = 9
            ),
            // 8 Vocational Skill Courses (ADULT-ONLY)
            CourseEntity(
                id = "crs-voc-tailor",
                titleEn = "Tailoring & Garment Stitching",
                titleHi = "सिलाई और वस्त्र निर्माण",
                titleGu = "સીવણકામ અને કપડાં તૈયાર કરવા",
                descriptionEn = "Learn measuring, cutting, sewing machine safety, and stitching basic garments.",
                descriptionHi = "नाप लेना, कटाई, सिलाई मशीन सुरक्षा और कपड़े सिलना सीखें।",
                descriptionGu = "માપ લેવું, કટિંગ, સિલાઈ મશીન સુરક્ષા અને કપડાં સીવતા શીખો.",
                learningObjectives = "Stitch a neat cotton tote bag and blouse/kurta seam.",
                audience = "ADULT",
                category = CourseCategory.VOCATIONAL.name,
                level = LearningLevel.BEGINNER.name,
                durationHours = 30,
                isVocational = true,
                requiresPracticalVerification = true
            ),
            CourseEntity(
                id = "crs-voc-cook",
                titleEn = "Hygienic Cooking & Tiffin Prep",
                titleHi = "स्वच्छ कुकिंग और टिफिन सेवा",
                titleGu = "સ્વચ્છ રસોઈ અને ટિફિન તૈયારી",
                descriptionEn = "Kitchen hygiene, balanced meal prep, portioning, and clean food packaging.",
                descriptionHi = "रसोई स्वच्छता, संतुलित भोजन और सुरक्षित पैकिंग कौशल।",
                descriptionGu = "રસોડાની સ્વચ્છતા, પૌષ્ટિક ભોજન અને સ્વચ્છ ટિફિન પેકિંગ.",
                learningObjectives = "Prepare hygienic meals following food safety standards.",
                audience = "ADULT",
                category = CourseCategory.VOCATIONAL.name,
                level = LearningLevel.BEGINNER.name,
                durationHours = 24,
                isVocational = true,
                requiresPracticalVerification = true
            ),
            CourseEntity(
                id = "crs-voc-house",
                titleEn = "Professional Housekeeping & Care",
                titleHi = "प्रोफेशनल हाउसकीपिंग प्रशिक्षण",
                titleGu = "વ્યાવસાયિક હાઉસકીપિંગ તાલીમ",
                descriptionEn = "Safe cleaning methods, room organization, sanitation chemicals safety, and hospitality.",
                descriptionHi = "सुरक्षित सफाई, कमरा व्यवस्था और स्वच्छता मानकों का प्रशिक्षण।",
                descriptionGu = "સુરક્ષિત સફાઈ, રૂમ વ્યવસ્થા અને સ્વચ્છતાના નિયમો.",
                learningObjectives = "Organize and sanitize workspaces safely using checklist routines.",
                audience = "ADULT",
                category = CourseCategory.VOCATIONAL.name,
                level = LearningLevel.BEGINNER.name,
                durationHours = 20,
                isVocational = true,
                requiresPracticalVerification = true
            ),
            CourseEntity(
                id = "crs-voc-garden",
                titleEn = "Urban Gardening & Nursery Care",
                titleHi = "बागवानी और नर्सरी देखभाल",
                titleGu = "બાગકામ અને નર્સરી સંભાળ",
                descriptionEn = "Soil preparation, composting, watering schedules, and seasonal plant care.",
                descriptionHi = "मिट्टी तैयारी, खाद बनाना, सिंचाई और पौधों की देखभाल।",
                descriptionGu = "માટી તૈયાર કરવી, ખાતર બનાવવું અને છોડની સંભાળ રાખવી.",
                learningObjectives = "Maintain healthy nursery saplings and kitchen garden beds.",
                audience = "ADULT",
                category = CourseCategory.VOCATIONAL.name,
                level = LearningLevel.BEGINNER.name,
                durationHours = 22,
                isVocational = true,
                requiresPracticalVerification = true
            ),
            CourseEntity(
                id = "crs-voc-elec",
                titleEn = "Basic Electrical Safety & Repairs",
                titleHi = "बेसिक इलेक्ट्रिकल सुरक्षा और मरम्मत",
                titleGu = "બેઝિક ઇલેક્ટ્રિકલ સુરક્ષા અને રિપેરિંગ",
                descriptionEn = "Electrical PPE, MCB switches, safe socket wiring, and LED bulb troubleshooting.",
                descriptionHi = "सुरक्षा उपकरण, स्विच बोर्ड, MCB और घरेलू बल्ब-सॉकेट मरम्मत।",
                descriptionGu = "સુરક્ષા સાધનો, MCB સ્વિચ, સોકેટ વાયરિંગ અને રિપેરિંગ.",
                learningObjectives = "Test circuits safely with tester/gloves and replace basic switches.",
                audience = "ADULT",
                category = CourseCategory.VOCATIONAL.name,
                level = LearningLevel.INTERMEDIATE.name,
                durationHours = 32,
                isVocational = true,
                requiresPracticalVerification = true
            ),
            CourseEntity(
                id = "crs-voc-plumb",
                titleEn = "Basic Plumbing & Tap Maintenance",
                titleHi = "बेसिक प्लंबिंग और नल मरम्मत",
                titleGu = "બેઝિક પ્લમ્બિંગ અને નળ સમારકામ",
                descriptionEn = "Fix leaking taps, seal PVC joints, clean traps, and conserve water.",
                descriptionHi = "टपकते नल ठीक करना, PVC पाइप जोड़ना और जल संरक्षण।",
                descriptionGu = "ટપકતા નળ રિપેર કરવા, PVC પાઈપ જોડવા અને પાણી બચાવવું.",
                learningObjectives = "Replace tap washers and assemble leak-free pipe joints.",
                audience = "ADULT",
                category = CourseCategory.VOCATIONAL.name,
                level = LearningLevel.BEGINNER.name,
                durationHours = 24,
                isVocational = true,
                requiresPracticalVerification = true
            ),
            CourseEntity(
                id = "crs-voc-pack",
                titleEn = "Warehouse Packaging & Dispatch",
                titleHi = "पैकेजिंग और इन्वेंटरी कौशल",
                titleGu = "પેકેજિંગ અને સ્ટોર ડિસ્પેચ",
                descriptionEn = "Safe box sealing, product labeling, counting batches, and workplace ergonomics.",
                descriptionHi = "सुरक्षित पैकिंग, लेबल लगाना, गिनती और सही उठाने की तकनीक।",
                descriptionGu = "સુરક્ષિત બોક્સ પેકિંગ, લેબલિંગ અને જથ્થાની ગણતરી.",
                learningObjectives = "Pack and label sample boxes accurately without damage.",
                audience = "ADULT",
                category = CourseCategory.VOCATIONAL.name,
                level = LearningLevel.BEGINNER.name,
                durationHours = 16,
                isVocational = true,
                requiresPracticalVerification = true
            ),
            CourseEntity(
                id = "crs-voc-comp",
                titleEn = "Computer Basics & Office Entry",
                titleHi = "कंप्यूटर बेसिक्स और डेटा एंट्री",
                titleGu = "કમ્પ્યુટર બેઝિક્સ અને ઓફિસ કામ",
                descriptionEn = "Using mouse and keyboard, typing in local languages, and creating simple documents.",
                descriptionHi = "कीबोर्ड-माउस चलाना, टाइपिंग और सरल दस्तावेज़ बनाना सीखें।",
                descriptionGu = "કીબોર્ડ-માઉસનો ઉપયોગ, ટાઈપિંગ અને સરળ દસ્તાવેજો બનાવવા.",
                learningObjectives = "Operate a desktop/laptop safely and fill a basic digital form.",
                audience = "ADULT",
                category = CourseCategory.VOCATIONAL.name,
                level = LearningLevel.INTERMEDIATE.name,
                durationHours = 26,
                isVocational = true,
                requiresPracticalVerification = true
            )
        )
        dao.insertCourses(courses)

        // 7. 50 Sample Lessons distributed across all 18 courses
        val lessons = mutableListOf<LessonEntity>()
        var lessonSeq = 1
        courses.forEachIndexed { courseIdx, course ->
            val countForCourse = if (courseIdx < 14) 3 else 2 // 14*3 + 4*2 = 42 + 8 = 50 lessons!
            for (step in 1..countForCourse) {
                val id = "lsn-$lessonSeq"
                val topicTag = course.titleEn.substringBefore(" ")
                lessons.add(
                    LessonEntity(
                        id = id,
                        courseId = course.id,
                        orderIndex = step,
                        titleEn = "Lesson $step: ${course.titleEn} (Part $step)",
                        titleHi = "पाठ $step: ${course.titleHi} (भाग $step)",
                        titleGu = "પાઠ $step: ${course.titleGu} (ભાગ $step)",
                        contentEn = "Welcome to Lesson $step of ${course.titleEn}. Focus on practical daily examples. Key goal: ${course.learningObjectives}",
                        contentHi = "${course.titleHi} के पाठ $step में आपका स्वागत है। रोज़मर्रा के आसान उदाहरणों से अभ्यास करें। उद्देश्य: ${course.learningObjectives}",
                        contentGu = "${course.titleGu} ના પાઠ $step માં આપનું સ્વાગત છે. રોજિંદા જીવનના સરળ ઉદાહરણો દ્વારા શીખો.",
                        audioScriptEn = "Hello learner! Listen carefully to Lesson $step of ${course.titleEn}. Repeat each word slowly and practice with confidence.",
                        audioScriptHi = "नमस्ते! ${course.titleHi} का पाठ $step ध्यान से सुनें। हर शब्द को धीरे-धीरे दोहराएं और आत्मविश्वास से अभ्यास करें।",
                        audioScriptGu = "નમસ્તે! ${course.titleGu} નો પાઠ $step ધ્યાનથી સાંભળો. દરેક શબ્દ ધીમેથી બોલો અને આત્મવિશ્વાસથી અભ્યાસ કરો.",
                        demoVisualHint = if (course.isVocational) "Trainer demonstration: Watch hand safety posture & tool alignment before trying." else "Visual guide: Trace each shape slowly and say the sound aloud.",
                        practiceActivity = if (course.isVocational) "Practice step $step at your center workbench under trainer supervision." else "Read 3 examples aloud and tap Listen to verify pronunciation.",
                        quizQuestion = when {
                            course.category == CourseCategory.DIGITAL_LITERACY.name -> "If someone calls asking for your bank OTP or PIN, what should you do?"
                            course.category == CourseCategory.BASIC_EDUCATION.name && course.id.contains("math") -> "If you have Rs. 50 and spend Rs. 20 on vegetables, how much remains?"
                            course.isVocational -> "What is the first step before starting $topicTag practical work?"
                            else -> "What helps you learn best in ${course.titleEn}?"
                        },
                        quizOptions = when {
                            course.category == CourseCategory.DIGITAL_LITERACY.name -> "Share it immediately|Never share OTP or PIN with anyone|Write it on the wall"
                            course.category == CourseCategory.BASIC_EDUCATION.name && course.id.contains("math") -> "Rs. 20|Rs. 30|Rs. 70"
                            course.isVocational -> "Skip safety checks|Check safety gear and clean tools first|Rush quickly"
                            else -> "Practice daily with patience|Never ask questions|Give up early"
                        },
                        quizCorrectIndex = when {
                            course.category == CourseCategory.DIGITAL_LITERACY.name -> 1
                            course.category == CourseCategory.BASIC_EDUCATION.name && course.id.contains("math") -> 1
                            course.isVocational -> 1
                            else -> 0
                        },
                        practicalRequirement = if (course.requiresPracticalVerification) "Requires Skill Trainer sign-off at Community Center." else "",
                        isDownloadedOffline = course.isDownloadedOffline
                    )
                )
                lessonSeq++
            }
        }
        dao.insertLessons(lessons)

        // 8. Enrollments, Progress, Assessments, Practical Assessments
        dao.insertEnrollments(
            listOf(
                LearningEnrollmentEntity("enr-1", "usr-adult-1", "crs-guj-adult", "usr-tch-1", "ACTIVE", 66, now - 5 * dayMs),
                LearningEnrollmentEntity("enr-2", "usr-adult-1", "crs-voc-tailor", "usr-trn-1", "ACTIVE", 33, now - 3 * dayMs),
                LearningEnrollmentEntity("enr-3", "usr-adult-2", "crs-math-adult", "usr-tch-1", "COMPLETED", 100, now - 10 * dayMs, now - dayMs),
                LearningEnrollmentEntity("enr-4", "usr-child-1", "crs-kids-guj", "usr-tch-1", "ACTIVE", 66, now - 4 * dayMs),
                LearningEnrollmentEntity("enr-5", "usr-child-1", "crs-kids-math", "usr-tch-1", "ACTIVE", 33, now - 2 * dayMs)
            )
        )

        dao.insertLessonProgressList(
            listOf(
                LessonProgressEntity("lp-1", "usr-adult-1", "lsn-1", "crs-guj-adult", true, 100, false, now - 2 * dayMs),
                LessonProgressEntity("lp-2", "usr-adult-1", "lsn-2", "crs-guj-adult", true, 100, false, now - dayMs),
                LessonProgressEntity("lp-3", "usr-child-1", "lsn-19", "crs-kids-guj", true, 100, false, now - dayMs)
            )
        )

        dao.insertAssessments(
            listOf(
                AssessmentEntity("asmt-1", "crs-guj-adult", "Gujarati Reading Check", "QUIZ", 60),
                AssessmentEntity("asmt-2", "crs-math-adult", "Money Counting Assessment", "QUIZ", 70),
                AssessmentEntity("asmt-3", "crs-voc-tailor", "Tailoring Seam Practical", "PRACTICAL", 75)
            )
        )

        dao.insertAssessmentResults(
            listOf(
                AssessmentResultEntity("ar-1", "asmt-1", "usr-adult-1", 90, true, "Great reading progress!", "usr-tch-1"),
                AssessmentResultEntity("ar-2", "asmt-2", "usr-adult-2", 85, true, "Accurate rupee change counting.", "usr-tch-1")
            )
        )

        dao.insertPracticalAssessments(
            listOf(
                PracticalAssessmentEntity("pa-1", "usr-adult-1", "crs-voc-tailor", "usr-trn-1", "Straight Seam & Machine Safety", "COMPETENT", "Clean stitching and safe needle guard handling."),
                PracticalAssessmentEntity("pa-2", "usr-adult-4", "crs-voc-elec", "usr-trn-2", "Socket Wiring Check", "NEEDS_PRACTICE", "Good progress; practice phase/neutral color check again.")
            )
        )

        // 9. Attendance & Referrals
        dao.insertAttendanceList(
            listOf(
                AttendanceEntity("att-1", "ctr-amd", "usr-adult-1", "usr-vol-1", "2026-12-07", "PRESENT", "Attended morning literacy session"),
                AttendanceEntity("att-2", "ctr-amd", "usr-child-1", "usr-tch-1", "2026-12-07", "PRESENT", "Active in Kids Stories"),
                AttendanceEntity("att-3", "ctr-srt", "usr-adult-3", "usr-vol-3", "2026-12-07", "PRESENT", "Tailoring workshop")
            )
        )

        dao.insertReferrals(
            listOf(
                ReferralEntity("ref-1", "usr-adult-2", "ctr-amd", "usr-vol-1", "DOCUMENTATION", "IN_PROGRESS", "Assisted with Aadhaar & bank passbook linkage"),
                ReferralEntity("ref-2", "usr-adult-3", "ctr-srt", "usr-vol-3", "HEALTHCARE", "OPEN", "Referred to community health camp")
            )
        )

        // 10. 5 Demo Sample Employers & Demo Job Listings (strictly marked DEMO)
        val demoEmployers = listOf(
            EmployerEntity("emp-1", "Narmada Cotton Co-op [DEMO SAMPLE]", "Garments & Tailoring", "Ahmedabad", "Kiran Desai", "DEMO_SAMPLE", isDemoEmployer = true, zeroFeePledgeAccepted = true),
            EmployerEntity("emp-2", "Sabarmati Green Gardens [DEMO SAMPLE]", "Horticulture & Landscaping", "Ahmedabad", "Ramesh Patel", "DEMO_SAMPLE", isDemoEmployer = true, zeroFeePledgeAccepted = true),
            EmployerEntity("emp-3", "Surat CleanCare Services [DEMO SAMPLE]", "Facility & Housekeeping", "Surat", "Anita Shah", "DEMO_SAMPLE", isDemoEmployer = true, zeroFeePledgeAccepted = true),
            EmployerEntity("emp-4", "Surya Volt Maintenance [DEMO SAMPLE]", "Electrical & Plumbing", "Vadodara", "Mahesh Joshi", "DEMO_SAMPLE", isDemoEmployer = true, zeroFeePledgeAccepted = true),
            EmployerEntity("emp-5", "Annapurna Community Kitchen [DEMO SAMPLE]", "Food & Packaging", "Ahmedabad", "Meena Trivedi", "DEMO_SAMPLE", isDemoEmployer = true, zeroFeePledgeAccepted = true)
        )
        dao.insertEmployers(demoEmployers)

        val demoJobs = listOf(
            JobOpportunityEntity("job-1", "emp-1", "Junior Stitching Assistant [DEMO]", "Tailoring, Straight Seam", "Naroda, Ahmedabad", "9:30 AM – 5:30 PM (Mon–Sat)", "₹11,000 – ₹13,500 / month (Zero Recruitment Fee)", isDemoListing = true),
            JobOpportunityEntity("job-2", "emp-2", "Park Nursery Helper [DEMO]", "Gardening, Soil & Watering", "Navrangpura, Ahmedabad", "7:00 AM – 2:00 PM", "₹10,500 / month + Tea/Meals (Zero Recruitment Fee)", isDemoListing = true),
            JobOpportunityEntity("job-3", "emp-3", "Center Housekeeping Associate [DEMO]", "Housekeeping, Hygiene Safety", "Udhna, Surat", "8:00 AM – 4:00 PM", "₹11,500 / month (Zero Recruitment Fee)", isDemoListing = true),
            JobOpportunityEntity("job-4", "emp-4", "Apprentice Electrical Helper [DEMO]", "Basic Electrical, Safety PPE", "Gotri, Vadodara", "9:00 AM – 6:00 PM", "₹12,500 / month (Zero Recruitment Fee)", isDemoListing = true),
            JobOpportunityEntity("job-5", "emp-5", "Tiffin Packaging & Kitchen Prep [DEMO]", "Cooking Hygiene, Packaging", "Paldi, Ahmedabad", "8:30 AM – 4:30 PM", "₹10,800 / month (Zero Recruitment Fee)", isDemoListing = true)
        )
        dao.insertJobs(demoJobs)

        dao.insertJobApplications(
            listOf(
                JobApplicationEntity("ja-1", "job-1", "usr-adult-1", "INTERVIEW_SCHEDULED", "Center trainer verified seam competency.")
            )
        )

        // 11. Notifications, Safeguarding Reports & Audit Logs
        dao.insertNotifications(
            listOf(
                NotificationEntity("not-1", "usr-adult-1", "Next Tailoring Practical", "Your trainer Bhavna scheduled a stitching check at 11:00 AM.", "SCHEDULE"),
                NotificationEntity("not-2", "usr-grd-1", "Aarav's Weekly Learning Report", "Aarav completed 2 Gujarati lessons with 100% quiz score.", "GUARDIAN_REPORT"),
                NotificationEntity("not-3", "usr-vol-1", "Center Attendance Reminder", "Please update afternoon attendance for Navrangpura Center.", "VOLUNTEER")
            )
        )

        dao.insertSafeguardingReports(
            listOf(
                SafeguardingReportEntity(
                    id = "sgr-1",
                    reportedByUserId = "usr-tch-1",
                    centerId = "ctr-amd",
                    severity = "LOW",
                    summary = "Guardian consent renewal reminder logged for Child Learner intake.",
                    status = "RESOLVED",
                    reviewerNotes = "Renewed and verified by Center Manager."
                )
            )
        )

        dao.insertAuditLogs(
            listOf(
                AuditLogEntity("aud-1", "usr-adm-1", UserRole.SUPER_ADMIN.name, "SEED_DEMO_DATA", "SYSTEM", "Initialized clearly marked [Sample]/[DEMO] records across 26 tables."),
                AuditLogEntity("aud-2", "usr-trn-1", UserRole.SKILL_TRAINER.name, "PRACTICAL_PASS", "usr-adult-1", "Verified Tailoring Straight Seam practical competency.")
            )
        )
    }
}
