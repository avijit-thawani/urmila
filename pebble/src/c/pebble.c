#include <pebble.h>

static Window *window;
static TextLayer *text;
static int32_t last_buzz;
static char display[80];

static void receive(DictionaryIterator *in, void *context) {
  Tuple *id = dict_find(in, MESSAGE_KEY_buzz);
  if (!id || id->length != 4 || !id->value->int32 || last_buzz == id->value->int32) return;
  last_buzz = id->value->int32;
  vibes_double_pulse();
}

// Average one second. Drop undeliverable samples instead of replaying stale posture.
static void sample(AccelData *data, uint32_t n) {
  int32_t x = 0, z = 0;
  if (!n) return;
  for (uint32_t i = 0; i < n; ++i) {
    x += data[i].x;
    z += data[i].z;
  }
  x /= (int32_t)n;
  z /= (int32_t)n;
  snprintf(display, sizeof(display), "Urmila\nX %ld\nZ %ld\nBack to exit", (long)x, (long)z);
  text_layer_set_text(text, display);
  DictionaryIterator *out;
  if (app_message_outbox_begin(&out) != APP_MSG_OK) return;
  dict_write_int32(out, MESSAGE_KEY_x, x);
  dict_write_int32(out, MESSAGE_KEY_z, z);
  dict_write_int32(out, MESSAGE_KEY_ack, last_buzz);
  app_message_outbox_send();
}

int main(void) {
  window = window_create();
  Layer *root = window_get_root_layer(window);
  text = text_layer_create(layer_get_bounds(root));
  text_layer_set_font(text, fonts_get_system_font(FONT_KEY_GOTHIC_24_BOLD));
  text_layer_set_text_alignment(text, GTextAlignmentCenter);
  layer_add_child(root, text_layer_get_layer(text));
  app_message_register_inbox_received(receive);
  app_message_open(128, 128);
  window_stack_push(window, true);
  accel_data_service_subscribe(10, sample);
  accel_service_set_sampling_rate(ACCEL_SAMPLING_10HZ);
  app_event_loop();
  accel_data_service_unsubscribe();
  text_layer_destroy(text);
  window_destroy(window);
}
