package com.example.movieappcompose2.data.remote.errors

class RetrofitException(val netError: NetError) :
    Exception(netError.userMessage())
