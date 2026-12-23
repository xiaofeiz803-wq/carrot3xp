cmake_minimum_required(VERSION 3.18)
project(carrot3hook)
add_library(carrot3hook SHARED hook.c)
target_link_libraries(carrot3hook log dl)