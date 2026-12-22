(ns aoc.day03-test
  (:require [clojure.test :refer [deftest is]]
            [aoc.day03 :as day03]))

(def input-a
  "
#...#
.....
.....
.....
#...#")

(def input-b
  "
.#..#  
.....
.....
.#..#
.....")

(def input-c
  "
.....
.....
.##..
.##..
.....")

(def input-d
  "
#.###
.##.#
##.##
.#.#.
.##.#")

(def input-e
  "
#..#
.##.
.##.
#..#")

(def input-f
  "
#...#
.....
..#.#
.....
#.#.#")
(def input-g
  "
#...#..
.......
..#...#
.......
#...#..
.......
..#...#")

(def input-h
  "
.##..
.##.#
.....
#.##.
..##.")

(def input-i
  "
#.#.#
.....
#.#.#
.....
#.#.#")

(def input-j
  "
#####
#####
#####
#####
#####")

(def input-k
  "
.#...
....#
.....
#....
...#.")

(def input-l
  "
..#..
.....
#...#
.....
..#..")

(def input-m
  "
....#..
.......
#......
.......
......#
.......
..#....")

(def input-n
  "
#..#..#
.......
.......
#..#..#
.......
.......
#..#..#")

(def input-o
  "
..#....
....#..
.#....#
...#...
#....#.
..#....
....#..")

(def input-p
  "
#.###
.##.#
##.##
.#.#.
.##.#")

(def input-q
  "
#######
#######
#######
#######
#######
#######
#######")

(deftest part1-test
  (is (= 1 (day03/part1 input-a)))
  (is (= 1 (day03/part1 input-b)))
  (is (= 1 (day03/part1 input-c)))
  (is (= 1 (day03/part1 input-d)))
  (is (= 2 (day03/part1 input-e)))
  (is (= 2 (day03/part1 input-f)))
  (is (= 2 (day03/part1 input-g)))
  (is (= 2 (day03/part1 input-h)))
  (is (= 5 (day03/part1 input-i)))
  (is (= 30 (day03/part1 input-j))))

(deftest part2-test
  (is (= 1 (day03/part2 input-a)))
  (is (= 1 (day03/part2 input-k)))
  (is (= 1 (day03/part2 input-l)))
  (is (= 1 (day03/part2 input-m)))
  (is (= 6 (day03/part2 input-n)))
  (is (= 6 (day03/part2 input-o)))
  (is (= 5 (day03/part2 input-p)))
  (is (= 196 (day03/part2 input-q))))

  ;; .X.#.  .X#..
  ;; .....  .#.#.
  ;; .#.#.  ..#..
  ;; .....  .....

  ;; size = 3 (point = (1, 0))
  ;; .#..#.  .X#...  .X.#..
  ;; ......  ....#.  .#....
  ;; ......  .#....  ....#.
  ;; .#..#.  ...#..  ..#...
  ;; ......  ......  ......
  ;;          rot=1   rot=2
