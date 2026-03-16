package com.example.reposerver.internal.metadata

object VersionComparator {
    fun compare(a: String, b: String): Int {
        val aTokens = tokenize(a)
        val bTokens = tokenize(b)
        val max = maxOf(aTokens.size, bTokens.size)
        for (i in 0 until max) {
            val left = aTokens.getOrNull(i)
            val right = bTokens.getOrNull(i)
            if (left == null) return -1
            if (right == null) return 1
            val cmp = compareToken(left, right)
            if (cmp != 0) return cmp
        }
        return 0
    }

    private fun tokenize(version: String): List<String> {
        return version.split(".", "-", "_").filter { it.isNotBlank() }
    }

    private fun compareToken(left: String, right: String): Int {
        val lNum = left.toIntOrNull()
        val rNum = right.toIntOrNull()
        return when {
            lNum != null && rNum != null -> lNum.compareTo(rNum)
            lNum != null -> 1
            rNum != null -> -1
            else -> left.compareTo(right)
        }
    }
}
