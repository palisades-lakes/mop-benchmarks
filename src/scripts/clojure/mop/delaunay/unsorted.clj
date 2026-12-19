(set! *warn-on-reflection* true)
(set! *unchecked-math* :warn-on-boxed)
;;----------------------------------------------------------------
(ns mop.delaunay.unsorted
  {:doc     "Use JavaFX to display a delaunay triangulation."
   :author  "palisades dot lakes at gmail dot com"
   :version "2026-12-18"}

  (:require
   [clojure.java.io :as io]
   [mop.commons.time :as mct]
   [mop.delaunay :as md])
  (:import
   [java.util Collection]
   [mop.java.geometry Generators]
   [mop.java.geometry.delaunay Site Util]
   [mop.java.geometry.delaunay.cdsbw CDSBWDelaunayBuilder]
   [mop.java.numbers Doubles]
   [mop.java.prng PRNG]))
;;----------------------------------------------------------------
;; call mvn -q install && clj src\scripts\clojure\mop\delaunay\unsorted.clj
;;----------------------------------------------------------------

(def builder-makers
  (concat
     (md/cdsbw-builders CDSBWDelaunayBuilder/UNSORTED_LOCATOR_BUILDERS)
    [md/make-jts md/make-hedge]))

;;----------------------------------------------------------------
(println)
(let [pointGenerator (Generators/vectorD2Generator
                       (Doubles/uniformGenerator
                         (PRNG/well44497b "seeds/Well44497b-2019-01-11.txt")
                         0.0 1.0))
      nsites (* 1024 1024)
      name (str "unsorted-uniform-" nsites)
      file (md/output-file "output" name)]
  (with-open [w (io/writer file)]
    (binding [*out* w]
      (mct/seconds "unsorted sites"
        (let [points (repeatedly nsites #(.next pointGenerator))
              frame (Util/triangleFrame ^Collection points)
              exclude (.vertices (.cmplx frame))
              builders (map (fn [maker] (maker frame)) builder-makers)
              sites (Site/make ^Collection points)]
          (mapv (fn [b]
                  (System/gc)
                  (md/triangulate b sites exclude))
            builders)))))
  (println (slurp file)))
(println)
;;----------------------------------------------------------------
