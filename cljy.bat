@echo off
:: palisades dot lakes at gmail dot com
:: 2026-12-13

set UNWARN=--enable-native-access=ALL-UNNAMED --sun-misc-unsafe-memory-access=allow

::set XMX=
::set XMX=-Xms29g -Xmx29g -Xmn11g
::set XMX=-Xms32g -Xmx32g
::set XMX=-Xms48g -Xmx48g
set XMX=-Xms52g -Xmx52g

set OPENS=--add-opens java.base/java.lang=ALL-UNNAMED --add-opens java.desktop/javax.imageio=ALL-UNNAMED --add-opens java.desktop/javax.imageio.plugins.tiff=ALL-UNNAMED --add-opens java.desktop/com.sun.imageio.plugins.tiff=ALL-UNNAMED --add-opens java.desktop/com.sun.imageio.plugins.png=ALL-UNNAMED

set CP=-cp ./src/scripts/clojure;lib/*

:: TODO: safer way of serializing arbitrary clojure functions built thru calls to fn
:: see https://clojure.org/news/2026/11/18/clojure-1-12-7
set SERIALIZED_FNS=-Dclojure.serializable.fns=true

set CLJOPTS=-Dclojure.main.report=stderr

set JAVA="%JAVA_HOME%\bin\java"

set PROF=-agentpath:"C:\Program Files\YourKit Java Profiler 2026.9.167\bin\windows-x86-64\yjpagent.dll=_no_java_version_check"

set CMD=%JAVA% %UNWARN% -ea %PROF% %XMX% %SERIALIZED_FNS% %OPENS% %CP% %CLJOPTS% clojure.main %*

::echo %CMD%
%CMD%
