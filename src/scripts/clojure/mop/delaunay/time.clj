(set! *warn-on-reflection* true)
(set! *unchecked-math* :warn-on-boxed)
;;----------------------------------------------------------------
(ns mop.delaunay.time
  {:doc     "Use JavaFX to display a delaunay triangulation."
   :author  "palisades dot lakes at gmail dot com"
   :version "2026-12-07"}

  (:require
   [mop.commons.time :as mct]
   [mop.delaunay :as md])
  (:import
   [java.util Collection Map]
   [javafx.scene Group]
   [mop.java.geometry Generators]
   [mop.java.geometry.delaunay DelaunayBuilder Util]
   [mop.java.jfx JFX JfxWorld]
   [mop.java.numbers Doubles]
   [mop.java.prng PRNG]))
;;----------------------------------------------------------------
;; call mvn install && cljfx src\scripts\clojure\mop\delaunay\time.clj
;;----------------------------------------------------------------
(def builder-makers
  [md/make-jts
   md/make-jts
   md/make-hedge
   md/make-qedge
   md/make-gg4
   md/make-robust-cdsbw
   md/make-cdsbw
   md/make-robust-cdsbw
   md/make-cdsbw
   ])
(defn jfx-edges ^Group [^DelaunayBuilder builder
                        ^Map sites
                        ^Collection exclude]
  (.prepareSites builder sites)
  (mct/seconds
    (str (.name builder) " " (count sites) "\n")
    (.insertPreparedSites builder))
  ;;----------------------------------------------------------------
  (let [edgeCoords (Util/edgeCoordinates (.emitMesh builder) exclude)]
    (JFX/edges edgeCoords (.color builder) (.name builder))))(defn make-world []
    (let [pointGenerator (Generators/vectorD2Generator
                           (Doubles/uniformGenerator
                             (PRNG/well44497b "seeds/Well44497b-2019-01-11.txt")
                             0.0 1.0))
          nsites (* 128 128)
          ^Iterable sites (repeatedly nsites #(.next pointGenerator))
          frame (Util/triangleFrame sites)
          builders (map (fn [maker] (maker frame)) builder-makers)
          exclude (.vertices (.cmplx frame))
          sites (Util/siteMap (into #{} sites))
          children (map #(md/jfx-edges % sites exclude) builders)
          group (Group. ^Collection children)]
      (.setId group "time-uniform")
      group))
; ;;----------------------------------------------------------------
  (System/setProperty "glass.win.uiScale" "2")
  (JfxWorld/setWorldBuilder make-world)
  (JfxWorld/launch JfxWorld (make-array String 0))
