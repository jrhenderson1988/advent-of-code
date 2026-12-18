(ns aoc.test-runner
  (:require [clojure.test :as test]
            [clojure.java.io :as io]))

(defn -main [& _]
  (let [files (file-seq (io/file "test"))
        namespaces
        (->> files
             (filter #(.endsWith (.getName %) "_test.clj"))
             (map (fn [file]
                    (-> (.getPath file)
                        (subs (count "test/"))
                        (.replace "/" ".")
                        (.replace "_" "-")
                        (.replace ".clj" "")
                        symbol)))
             vec)]

    (doseq [ns namespaces]
      (require ns))

    (let [result (apply test/run-tests namespaces)]
      (when (pos? (+ (:fail result) (:error result)))
        (System/exit 1)))))