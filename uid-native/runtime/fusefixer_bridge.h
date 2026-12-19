#pragma once

bool fusefixer_bridge_is_target_process(const char *process_name);
bool fusefixer_bridge_is_enabled_by_config();
void fusefixer_bridge_prepare();
bool fusefixer_bridge_start();
