Compile-time stand-ins for the two libraries Buddies' packet mixins target (Resourceful Lib and Blackgear's Platform), so
`buddies-mod` builds without those jars. They hold only the class names the mixins mention, no code from those mods;
the real classes come from the pack at run time.

    javac -d /tmp/budstubs $(find tools/build_stubs/buddies -name '*.java')
    EXTRA_CP=/tmp/budstubs bash tools/build_mod.sh buddies-mod <out.jar>
