(ns aoc.day02-test
  (:require [clojure.test :refer [deftest is]]
            [aoc.day02 :as day02]))

(deftest part1-test
  (is (= 16 (day02/part1 "obbvb")))
  (is (= 11 (day02/part1 "roygbv")))
  (is (= 30 (day02/part1 "vbgyor")))
  (is (= 35 (day02/part1 "vvvvvv"))))

(deftest part2-test
  (is (= 32 (day02/part2 "rybryb")))
  (is (= 33 (day02/part2 "vrvbvg")))
  (is (= 55 (day02/part2 "groovyyoyo")))
  (is (= 103 (day02/part2 "roygbvroygbvroygbv"))))

