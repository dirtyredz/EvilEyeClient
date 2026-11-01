package io.github.dirtyredz.evileyeclient.screens.controls;

/**
 * Plain snapshot of one key binding, holding only what searching and filtering need.
 *
 * @param name        translated binding name
 * @param category    translated category name; consecutive records with the same category form one group
 * @param keyName     display name of the bound key including modifiers, or empty when unbound
 * @param unbound     the binding has no key
 * @param conflicting the key conflicts with another binding under NeoForge's rules
 */
public record KeyRecord(String name, String category, String keyName, boolean unbound, boolean conflicting) {
}
