(set! *warn-on-reflection* true)
(set! *unchecked-math* :warn-on-boxed)
;;----------------------------------------------------------------
(ns mop.delaunay.time
  {:doc     "Use JavaFX to display a delaunay triangulation."
   :author  "palisades dot lakes at gmail dot com"
   :version "2026-12-09"}

  (:require
   [clojure.java.io :as io]
   [mop.commons.time :as mct]
   [mop.delaunay :as md])
  (:import
   [mop.java.geometry Generators]
   [mop.java.geometry.delaunay Util]
   [mop.java.numbers Doubles]
   [mop.java.prng PRNG]))
;;----------------------------------------------------------------
;; call mvn install && cljfx src\scripts\clojure\mop\delaunay\time.clj
;;----------------------------------------------------------------
(def builder-makers
  [
   md/make-jts
   ;md/make-hedge
   ;md/make-qedge
   ;md/make-gg4
   md/make-cdsbw
   md/make-hppc
   md/make-cdsbw
   md/make-hppc
   ;md/make-robust-cdsbw
   ])

;;----------------------------------------------------------------
(mct/seconds "time"
  (let [name "time-uniform"
        file (md/output-file "output" name)
        pointGenerator (Generators/vectorD2Generator
                         (Doubles/uniformGenerator
                           (PRNG/well44497b
                             "seeds/Well44497b-2019-01-11.txt")
                           0.0 1.0))
        nsites (* 1024 1024)
        sites (repeatedly nsites #(.next pointGenerator))
        frame (Util/triangleFrame ^Iterable sites)
        exclude (.vertices (.cmplx frame))
        builders (map (fn [maker] (maker frame)) builder-makers)
        sites (Util/siteMap (into #{} sites))
        children (with-open [w (io/writer file)]
                   (binding [*out* w]
                     (mapv #(md/triangulate % sites exclude) builders)))]
    (println (count children))
    (println (slurp file))))
;;----------------------------------------------------------------
