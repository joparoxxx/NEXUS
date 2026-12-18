#pragma once

#include <chrono>
#include <condition_variable>
#include <mutex>

namespace emucorex::android
{

// Thread-safe startup state gate. Callers must hold the owning runtime mutex
// while invoking these methods, except that WaitFor temporarily releases it.
class VmStartupGate
{
public:
	enum class State
	{
		Idle,
		Pending,
		Succeeded,
		Failed
	};

	State Snapshot() const
	{
		return state_;
	}

	bool IsPending() const
	{
		return state_ == State::Pending;
	}

	bool Succeeded() const
	{
		return state_ == State::Succeeded;
	}

	void Begin()
	{
		state_ = State::Pending;
	}

	bool Complete(bool succeeded)
	{
		if (state_ != State::Pending)
			return false;

		state_ = succeeded ? State::Succeeded : State::Failed;
		cv_.notify_all();
		return true;
	}

	template <typename Rep, typename Period>
	bool WaitFor(std::unique_lock<std::mutex>& lock,
	             const std::chrono::duration<Rep, Period>& timeout)
	{
		return cv_.wait_for(lock, timeout, [this] {
			return state_ != State::Pending;
		});
	}

private:
	State state_ = State::Idle;
	std::condition_variable cv_;
};

} // namespace emucorex::android
