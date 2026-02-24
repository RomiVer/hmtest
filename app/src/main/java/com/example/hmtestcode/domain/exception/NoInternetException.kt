package com.example.hmtestcode.domain.exception

import java.io.IOException

class NoInternetException(
    message: String = "No internet connection",
) : IOException(message)

