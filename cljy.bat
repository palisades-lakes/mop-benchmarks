@echo off
:: palisades dot lakes at gmail dot com
:: 2026-12-05
:: yourkit profiling

set UNWARN=--enable-native-access=ALL-UNNAMED --sun-misc-unsafe-memory-access=allow

set XMX=
::set XMX=-Xms29g -Xmx29g -Xmn11g
::set XMX=-Xms48g -Xmx48g -Xmn16g

set OPENS=--add-opens java.base/java.lang=ALL-UNNAMED --add-opens java.desktop/javax.imageio=ALL-UNNAMED --add-opens java.desktop/javax.imageio.plugins.tiff=ALL-UNNAMED --add-opens java.desktop/com.sun.imageio.plugins.tiff=ALL-UNNAMED --add-opens java.desktop/com.sun.imageio.plugins.png=ALL-UNNAMED

set CP=-cp ./src/scripts/clojure;lib/*

:: TODO: safer way of serializing arbitrary clojure functions built thru calls to fn
:: see https://clojure.org/news/2026/11/18/clojure-1-12-7
set SERIALIZED_FNS=-Dclojure.serializable.fns=true

set PROF=-agentpath:"C:\Program Files\YourKit Java Profiler 2026.9.167\bin\windows-x86-64\yjpagent.dll=_no_java_version_check"

set CLJOPTS=-Dclojure.main.report=stderr

set JAVA="%JAVA_HOME%\bin\java"
set CMD=%JAVA% %UNWARN% -ea %PROF% %GC% %XMX% %TRACE% %SERIALIZED_FNS% %OPENS% %CP% %UNWARN% %CLJOPTS% clojure.main %*
::echo %CMD%
%CMD%

