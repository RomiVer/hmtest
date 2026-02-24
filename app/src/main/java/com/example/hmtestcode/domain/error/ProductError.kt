package com.example.hmtestcode.domain.error

sealed class ProductError(
    override val message: String,
) : Exception(message) {

    class NoInternet :
        ProductError("No internet connection. Please check your network and try again.")

    class Timeout : ProductError("The request timed out. Please try again.")

    class Server(code: Int) : ProductError("Server error ($code). Please try again later.")

    class EmptyResult : ProductError("No products found. Try a different search.")

    class Unknown(message: String = "Something went wrong. Please try again.") :
        ProductError(message)
}


