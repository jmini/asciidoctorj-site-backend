/** Calls the function once, when there was no other call during the delay. */
export function debounce(callback, delay) {
  let timer;
  return function () {
    clearTimeout(timer);
    timer = setTimeout(callback, delay);
  };
}

/** Calls the function at once, then at most once per delay. The last call is never lost. */
export function throttle(callback, delay) {
  let timer = null;
  let again = false;
  return function call() {
    if (timer !== null) {
      again = true;
      return;
    }
    callback();
    timer = setTimeout(function () {
      timer = null;
      if (again) {
        again = false;
        call();
      }
    }, delay);
  };
}
