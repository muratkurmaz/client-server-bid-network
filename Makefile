JAVAC = javac
JAVA = java
SRC_DIR = src/main/java
BUILD_DIR = build/classes
MAIN_CLASSES = $(SRC_DIR)/auction/*.java
PORT ?= 6001

.PHONY: all build run-server show demo clean

all: build

build:
	mkdir -p $(BUILD_DIR)
	$(JAVAC) -d $(BUILD_DIR) $(MAIN_CLASSES)

run-server: build
	$(JAVA) -cp $(BUILD_DIR) auction.Server $(PORT)

show: build
	$(JAVA) -cp $(BUILD_DIR) auction.Client --port $(PORT) show

demo: build
	@echo "Start the server in another terminal with: make run-server"
	$(JAVA) -cp $(BUILD_DIR) auction.Client --port $(PORT) item laptop
	$(JAVA) -cp $(BUILD_DIR) auction.Client --port $(PORT) bid laptop 120.50
	$(JAVA) -cp $(BUILD_DIR) auction.Client --port $(PORT) show

clean:
	rm -rf build logs
