(ns aoc.day03-test
  (:require [clojure.test :refer [deftest is]]
            [aoc.day03 :as day03]))

(def one-square-a
  "
#...#
.....
.....
.....
#...#")

(def one-square-b
  "
.#..#  
.....
.....
.#..#
.....")

(def one-square-c
  "
.....
.....
.##..
.##..
.....")

(def one-square-d
  "
#.###
.##.#
##.##
.#.#.
.##.#")

(def two-square-a
  "
#..#
.##.
.##.
#..#")

(def two-square-b
  "
#...#
.....
..#.#
.....
#.#.#")
(def two-square-c
  "
#...#..
.......
..#...#
.......
#...#..
.......
..#...#")

(def two-square-d
  "
.##..
.##.#
.....
#.##.
..##.")

(def five-square
  "
#.#.#
.....
#.#.#
.....
#.#.#")

(def thirty-square
  "
#####
#####
#####
#####
#####")

(deftest part1-test
  (is (= 1 (day03/part1 one-square-a)))
  (is (= 1 (day03/part1 one-square-b)))
  (is (= 1 (day03/part1 one-square-c)))
  (is (= 1 (day03/part1 one-square-d)))
  (is (= 2 (day03/part1 two-square-a)))
  (is (= 2 (day03/part1 two-square-b)))
  (is (= 2 (day03/part1 two-square-c)))
  (is (= 2 (day03/part1 two-square-d)))
  (is (= 5 (day03/part1 five-square)))
  (is (= 30 (day03/part1 thirty-square))))
