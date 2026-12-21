cmake_minimum_required(VERSION 3.22.1)
project("hajixiao")

add_library(hajixiao SHARED native-lib.cpp)

find_library(log-lib log)
target_link_libraries(hajixiao ${log-lib})
