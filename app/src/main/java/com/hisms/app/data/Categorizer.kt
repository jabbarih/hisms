package com.hisms.app.data

object Categorizer {

    private val otpKeywords = listOf(
        "رمز یکبار", "رمز یک بار", "رمز پویا", "otp", "verification", "verify",
        "code", "passcode", "one-time", "one time", "کد تایید", "کد تأیید", "کد ورود"
    )

    private val bankKeywords = listOf(
        "بانک", "حساب", "واریز", "برداشت", "مانده", "کارت", "پرداخت", "شبا", "شتاب",
        "bank", "debited", "credited", "a/c", "avl bal", "balance", "upi",
        "txn", "transaction", "نقدی", "انتقال"
    )

    private val offerKeywords = listOf(
        "تخفیف", "کمپین", "جایزه", "هدیه", "فروش ویژه", "حراج", "لغو11", "لغو 11",
        "offer", "discount", "sale", "gift", "reward", "promo"
    )

    private val englishOfferWordRegex = Regex("\\b(off|win|limited)\\b", RegexOption.IGNORE_CASE)
    private val discountPercentRegex = Regex("\\d+\\s*%")
    private val digits4to8Regex = Regex("(?<!\\d)\\d{4,8}(?!\\d)")

    fun categorize(body: String, address: String): MessageCategory {
        val text = body.lowercase()
        val isOtp = otpKeywords.any { text.contains(it) } && digits4to8Regex.containsMatchIn(body)
        if (isOtp) return MessageCategory.OTP

        if (bankKeywords.any { text.contains(it) }) return MessageCategory.BANK
        if (offerKeywords.any { text.contains(it) } ||
            englishOfferWordRegex.containsMatchIn(body) ||
            discountPercentRegex.containsMatchIn(body)
        ) {
            return MessageCategory.OFFERS
        }

        val isAlphaSender = address.any { it.isLetter() }
        if (isAlphaSender) return MessageCategory.OTHER

        return MessageCategory.PERSONAL
    }

    fun extractOtp(body: String): String? {
        val pattern = Regex("(?:کد|رمز|code|otp|verify)[^0-9]{0,20}?([0-9]{4,8})", RegexOption.IGNORE_CASE)
        val direct = pattern.find(body)?.groupValues?.get(1)
        if (direct != null) return direct
        val lower = body.lowercase()
        if (otpKeywords.any { lower.contains(it) }) {
            return digits4to8Regex.find(body)?.value
        }
        return null
    }
}
