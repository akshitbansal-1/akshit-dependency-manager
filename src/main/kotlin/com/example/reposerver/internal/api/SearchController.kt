package com.example.reposerver.internal.api

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
class SearchController(
    private val searchService: SearchService
) {
    @GetMapping("/search")
    fun search(@RequestParam("q") query: String): List<SearchService.SearchResult> {
        return searchService.search(query)
    }
}
