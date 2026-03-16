package com.example.reposerver

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class RepoServerApplication

fun main(args: Array<String>) {
    runApplication<RepoServerApplication>(*args)
}
