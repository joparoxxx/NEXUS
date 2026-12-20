#include "emucorex/vm_startup_gate.h"

#include <atomic>
#include <chrono>
#include <cstdio>
#include <mutex>
#include <thread>

using emucorex::android::VmStartupGate;
using namespace std::chrono_literals;

namespace
{
int failures = 0;
void Check(bool condition, const char* message)
{
	if (!condition) { std::fprintf(stderr, "FAIL: %s\n", message); ++failures; }
}

void TestTimeoutRejectsLateStartupCallback()
{
	VmStartupGate gate;
	std::mutex mutex;
	std::unique_lock lock(mutex);
	gate.Begin();
	Check(!gate.WaitFor(lock, 5ms), "startup wait reports timeout while still pending");
	Check(gate.Complete(false), "timeout cleanup transitions pending startup to failed");
	Check(!gate.Complete(true), "late successful callback cannot overwrite timeout failure");
	Check(gate.Snapshot() == VmStartupGate::State::Failed, "timeout failure remains terminal");
}

void TestSuccessfulStartupWakesWaiter()
{
	VmStartupGate gate;
	std::mutex mutex;
	{ std::lock_guard lock(mutex); gate.Begin(); }
	std::atomic_bool completed{false};
	std::thread waiter([&]() {
		std::unique_lock lock(mutex);
		completed.store(gate.WaitFor(lock, 2s), std::memory_order_release);
	});
	{ std::lock_guard lock(mutex); gate.Complete(true); }
	waiter.join();
	Check(completed.load(std::memory_order_acquire), "successful startup wakes waiter");
	Check(gate.Succeeded(), "successful startup reaches succeeded state");
}

void TestShutdownWakesPendingStartupAsFailure()
{
	VmStartupGate gate;
	std::mutex mutex;
	{ std::lock_guard lock(mutex); gate.Begin(); }
	std::atomic_bool completed{false};
	std::thread waiter([&]() {
		std::unique_lock lock(mutex);
		completed.store(gate.WaitFor(lock, 2s), std::memory_order_release);
	});
	{ std::lock_guard lock(mutex); gate.Complete(false); }
	waiter.join();
	Check(completed.load(std::memory_order_acquire), "shutdown failure wakes startup waiter");
	Check(gate.Snapshot() == VmStartupGate::State::Failed, "shutdown leaves startup failed");
	Check(!gate.Complete(true), "callback after shutdown is ignored");
}
}

int main()
{
	TestTimeoutRejectsLateStartupCallback();
	TestSuccessfulStartupWakesWaiter();
	TestShutdownWakesPendingStartupAsFailure();
	std::printf("VmStartupGate tests: %s (%d failures)\n", failures == 0 ? "PASS" : "FAIL", failures);
	return failures == 0 ? 0 : 1;
}
