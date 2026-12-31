// The Pebble companion runs this relay on the same phone as Urmila.
var busy = false;
Pebble.addEventListener('appmessage', function(event) {
  if (busy) return;
  var p = event.payload;
  var req = new XMLHttpRequest();
  req.onload = function() {
    busy = false;
    var id = Number(req.responseText);
    if (req.status === 200 && id > 0 && id !== p.ack) Pebble.sendAppMessage({buzz:id});
  };
  req.onerror = req.ontimeout = function() { busy = false; };
  try {
    busy = true;
    req.open('POST', 'http://127.0.0.1:48719/pose/' + p.x + '/' + p.z + '/' + p.ack);
    req.timeout = 2000;
    req.send('');
  } catch (e) { busy = false; }
});
