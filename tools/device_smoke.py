import subprocess as sp, time, xml.etree.ElementTree as ET, re, pathlib
out=pathlib.Path("device-evidence");out.mkdir(exist_ok=True)
def adb(*args): return sp.check_output(["adb",*args],stderr=sp.STDOUT).decode(errors="replace")
def shell(*args): return adb("shell",*args)
def nodes():
    shell("uiautomator","dump","/sdcard/window.xml")
    return list(ET.fromstring(shell("cat","/sdcard/window.xml")).iter("node"))
def click(label, contains=False, timeout=35):
    end=time.monotonic()+timeout
    while time.monotonic()<end:
        for n in nodes():
            t=n.get("text","");d=n.get("content-desc","")
            if (label in t or label in d) if contains else (label==t or label==d):
                xy=list(map(int,re.findall(r"\d+",n.get("bounds",""))))
                if len(xy)==4:
                    shell("input","tap",str((xy[0]+xy[2])//2),str((xy[1]+xy[3])//2));time.sleep(1);return
        time.sleep(1)
    raise RuntimeError("Not found: "+label)
def screenshot(name):
    time.sleep(1)
    (out/(name+".png")).write_bytes(sp.check_output(["adb","exec-out","screencap","-p"]))
def assert_text(label,timeout=45):
    end=time.monotonic()+timeout
    while time.monotonic()<end:
        if any(label in n.get("text","") for n in nodes()):return
        time.sleep(1)
    raise RuntimeError("Missing: "+label)
def scroll():
    shell("input","swipe","500","1450","500","450","450");time.sleep(1)
def find_scrolling(label,contains=False):
    for _ in range(6):
        try:click(label,contains,timeout=3);return
        except RuntimeError:scroll()
    raise RuntimeError("Could not locate "+label)
adb("install","-r","apk/app-debug.apk")
shell("am","start","-n","ru.student.bookshelf/.SearchActivity")
assert_text("BookShelf")
screenshot("01-home")
click("Название книги")
shell("input","text","Pride%sand%sPrejudice")
shell("input","keyevent","4")
find_scrolling("Поиск без интернета")
assert_text("Pride and Prejudice",90)
# Wait for search completion; visible book title alone may be the query header.
assert_text("Офлайн: показано",90)
screenshot("02-results")
# click a matching result, not the header: find list card title below header.
matches=[n for n in nodes() if n.get("text")=="Pride and Prejudice"]
if len(matches)<2: raise RuntimeError("Expected book card")
xy=list(map(int,re.findall(r"\d+",matches[-1].get("bounds",""))))
shell("input","tap",str((xy[0]+xy[2])//2),str((xy[1]+xy[3])//2))
assert_text("О книге")
screenshot("03-details")
find_scrolling("Добавить в избранное")
assert_text("Убрать из библиотеки")
click("Библиотека",True)
assert_text("Моя библиотека")
assert_text("Pride and Prejudice")
screenshot("04-library")
click("Поиск",True)
click("Настройки")
assert_text("Оформление")
click("Тёмная")
assert_text("Тёмная")
screenshot("05-settings")
(out/"result.txt").write_text("PASS: install, launch, offline title search, details, save, library, dark theme. API 35 emulator. Online API and other functions not tested.\n",encoding="utf-8")
