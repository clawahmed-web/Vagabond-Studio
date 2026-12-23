cmake_minimum_required(VERSION 3.22.1)
project(vagabond_engine LANGUAGES CXX)

option(VAGABOND_BUILD_NATIVE_TESTS "Build host-side native engine tests" OFF)

add_library(vagabond_core STATIC
    core/scene_graph.cpp
    particles/particle_system.cpp
)
set_target_properties(vagabond_core PROPERTIES POSITION_INDEPENDENT_CODE ON)
target_include_directories(vagabond_core PUBLIC ${CMAKE_CURRENT_SOURCE_DIR})
target_compile_features(vagabond_core PUBLIC cxx_std_20)
target_compile_options(vagabond_core PRIVATE -Wall -Wextra -Wpedantic)

if(ANDROID)
    add_library(vagabond_engine SHARED core/native_bridge.cpp)
    target_compile_features(vagabond_engine PRIVATE cxx_std_20)
    target_compile_options(vagabond_engine PRIVATE -Wall -Wextra -Wpedantic)
    target_link_libraries(vagabond_engine PRIVATE vagabond_core)

    find_library(log-lib log)
    find_library(android-lib android)
    find_library(vulkan-lib vulkan REQUIRED)
    target_link_libraries(vagabond_engine PRIVATE ${log-lib} ${android-lib} ${vulkan-lib})
endif()

if(VAGABOND_BUILD_NATIVE_TESTS)
    enable_testing()
    add_executable(vagabond_native_tests tests/native_engine_tests.cpp)
    target_link_libraries(vagabond_native_tests PRIVATE vagabond_core)
    target_compile_features(vagabond_native_tests PRIVATE cxx_std_20)
    target_compile_options(vagabond_native_tests PRIVATE -Wall -Wextra -Wpedantic)
    add_test(NAME vagabond_native_tests COMMAND vagabond_native_tests)
endif()
