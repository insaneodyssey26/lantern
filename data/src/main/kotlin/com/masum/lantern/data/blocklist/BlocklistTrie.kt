package com.masum.lantern.data.blocklist

internal class BlocklistTrie {

    private val root = TrieNode()
    private var _size = 0

    val size: Int get() = _size

    fun insert(domain: String) {
        var end = domain.length
        while (end > 0 && domain[end - 1] == '.') end--
        if (end == 0) return

        var node = root
        var i = end - 1
        while (i >= 0) {
            val dot = domain.lastIndexOf('.', i)
            val start = dot + 1
            if (start < end) {
                val label = domain.substring(start, end)
                val map = node.children ?: HashMap<String, TrieNode>(2).also { node.children = it }
                node = map.getOrPut(label) { TrieNode() }
            }
            end = dot
            i = dot - 1
        }
        if (node !== root && !node.isEnd) {
            node.isEnd = true
            _size++
        }
    }

    fun matches(domain: String): Boolean {
        var end = domain.length
        while (end > 0 && domain[end - 1] == '.') end--
        if (end == 0) return false

        var node = root
        var i = end - 1
        while (i >= 0) {
            if (node.isEnd) return true
            val dot = domain.lastIndexOf('.', i)
            val start = dot + 1
            if (start < end) {
                val label = domain.substring(start, end)
                node = node.children?.get(label) ?: return false
            }
            end = dot
            i = dot - 1
        }
        return node.isEnd
    }

    private class TrieNode {
        var children: HashMap<String, TrieNode>? = null
        var isEnd = false
    }
}
