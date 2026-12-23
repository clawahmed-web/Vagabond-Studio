cmake_minimum_required(VERSION 3.22.1)
project(vagabond_engine LANGUAGES CXX)

add_library(vagabond_engine SHARED
    core/native_bridge.cpp
    core/scene_graph.cpp
    particles/particle_system.cpp
)

target_compile_features(vagabond_engine PRIVATE cxx_std_20)
target_compile_options(vagabond_engine PRIVATE -Wall -Wextra -Wpedantic)

find_library(log-lib log)
target_link_libraries(vagabond_engine PRIVATE ${log-lib})
