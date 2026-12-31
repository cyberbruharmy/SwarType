import { getNativeModule, isNativeModuleAvailable, type DictionaryEntry } from '@native';
import { useCallback, useEffect, useMemo, useState } from 'react';
import {
  Alert,
  FlatList,
  KeyboardAvoidingView,
  Modal,
  Platform,
  Pressable,
  Text,
  TextInput,
  View,
} from 'react-native';
import { useSafeAreaInsets } from 'react-native-safe-area-context';

import { Button, IconButton, SearchField } from '@/components/ui';
import { makeStyles, useTheme } from '@/theme';

const MAX_WORDS = 500;

export default function DictionaryScreen() {
  const { colors } = useTheme();
  const styles = useStyles();
  const insets = useSafeAreaInsets();

  const [entries, setEntries] = useState<DictionaryEntry[]>([]);
  const [query, setQuery] = useState('');
  const [loading, setLoading] = useState(isNativeModuleAvailable);
  const [statusMessage, setStatusMessage] = useState<string | null>(null);

  const [modalOpen, setModalOpen] = useState(false);
  const [editingOriginalHeard, setEditingOriginalHeard] = useState<string | null>(null);
  const [heardAs, setHeardAs] = useState('');
  const [writeAs, setWriteAs] = useState('');

  useEffect(() => {
    if (!isNativeModuleAvailable) return;
    let active = true;
    getNativeModule()
      .getDictionary()
      .then((loaded) => {
        if (active) setEntries(loaded);
      })
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => {
      active = false;
    };
  }, []);

  const persist = useCallback(async (next: DictionaryEntry[]) => {
    if (!isNativeModuleAvailable) {
      setEntries(next);
      return;
    }
    const saved = await getNativeModule().saveDictionary(next);
    setEntries(saved);
  }, []);

  const filtered = useMemo(() => {
    const q = query.trim().toLowerCase();
    if (!q) return entries;
    return entries.filter(
      (e) => e.heardAs.toLowerCase().includes(q) || e.writeAs.toLowerCase().includes(q)
    );
  }, [entries, query]);

  const openAdd = () => {
    if (entries.length >= MAX_WORDS) {
      Alert.alert('Limit reached', `You can save up to ${MAX_WORDS} word pairs.`);
      return;
    }
    setEditingOriginalHeard(null);
    setHeardAs('');
    setWriteAs('');
    setModalOpen(true);
  };

  const openEdit = (entry: DictionaryEntry) => {
    setEditingOriginalHeard(entry.heardAs);
    setHeardAs(entry.heardAs);
    setWriteAs(entry.writeAs);
    setModalOpen(true);
  };

  const saveEntry = async () => {
    const heard = heardAs.trim();
    const write = writeAs.trim();
    if (!heard || !write) {
      Alert.alert('Both fields required', 'Enter both what SwarType hears and what it should write.');
      return;
    }
    const targetKey = (editingOriginalHeard ?? heard).toLowerCase();
    const remaining = entries.filter(
      (e) => e.heardAs.toLowerCase() !== targetKey && e.heardAs.toLowerCase() !== heard.toLowerCase()
    );
    if (remaining.length >= MAX_WORDS) {
      Alert.alert('Limit reached', `You can save up to ${MAX_WORDS} word pairs.`);
      return;
    }
    const next = [{ heardAs: heard, writeAs: write }, ...remaining];
    await persist(next);
    setModalOpen(false);
    setStatusMessage(null);
  };

  const deleteEntry = (entry: DictionaryEntry) => {
    Alert.alert('Delete word?', `Remove "${entry.heardAs}" → "${entry.writeAs}"?`, [
      { text: 'Cancel', style: 'cancel' },
      {
        text: 'Delete',
        style: 'destructive',
        onPress: () => {
          void persist(entries.filter((e) => e.heardAs.toLowerCase() !== entry.heardAs.toLowerCase()));
        },
      },
    ]);
  };

  const handleExport = async () => {
    if (!isNativeModuleAvailable) return;
    try {
      const ok = await getNativeModule().exportDictionary();
      if (ok) setStatusMessage('Dictionary exported as JSON.');
    } catch (err) {
      Alert.alert('Export failed', err instanceof Error ? err.message : 'Could not export dictionary.');
    }
  };

  const handleImport = async () => {
    if (!isNativeModuleAvailable) return;
    try {
      const imported = await getNativeModule().importDictionary();
      if (imported !== null) {
        setEntries(imported);
        setStatusMessage(`Dictionary updated (${imported.length} words).`);
      }
    } catch (err) {
      Alert.alert('Import failed', err instanceof Error ? err.message : 'Could not import JSON file.');
    }
  };

  return (
    <View style={styles.root}>
      <View style={styles.top}>
        <Text style={styles.subtitle}>
          Fix names or technical terms SwarType mishears. Applied once when you finish speaking.
        </Text>
        <View style={styles.actionsRow}>
          <View style={styles.addBtn}>
            <Button
              label="Add word"
              onPress={openAdd}
              disabled={entries.length >= MAX_WORDS}
            />
          </View>
          <IconButton icon="download-outline" label="Import dictionary JSON" onPress={handleImport} />
          <IconButton icon="share-outline" label="Export dictionary JSON" onPress={handleExport} />
        </View>
        <SearchField value={query} onChange={setQuery} placeholder="Search words" />
        <View style={styles.metaRow}>
          <Text style={styles.metaText}>
            {entries.length} / {MAX_WORDS} pairs
          </Text>
          {statusMessage ? <Text style={styles.statusText}>{statusMessage}</Text> : null}
        </View>
      </View>

      <FlatList
        data={filtered}
        keyExtractor={(item) => item.heardAs.toLowerCase()}
        contentContainerStyle={[styles.list, { paddingBottom: insets.bottom + 24 }]}
        ListEmptyComponent={
          <Text style={styles.empty}>
            {loading
              ? 'Loading…'
              : query
                ? 'No matching words.'
                : 'No custom words yet. Tap "Add word" to add your first pair.'}
          </Text>
        }
        renderItem={({ item }) => (
          <Pressable
            accessibilityRole="button"
            accessibilityLabel={`Edit ${item.heardAs} to ${item.writeAs}`}
            android_ripple={{ color: colors.ripple }}
            onPress={() => openEdit(item)}
            style={styles.cardRow}
          >
            <View style={styles.pairText}>
              <Text style={styles.writeText}>{item.writeAs}</Text>
              <Text style={styles.heardText}>Heard as: {item.heardAs}</Text>
            </View>
            <IconButton
              icon="trash-outline"
              label={`Delete ${item.heardAs}`}
              onPress={() => deleteEntry(item)}
              color={colors.danger}
            />
          </Pressable>
        )}
      />

      <Modal visible={modalOpen} transparent animationType="fade" onRequestClose={() => setModalOpen(false)}>
        <KeyboardAvoidingView
          behavior={Platform.OS === 'ios' ? 'padding' : undefined}
          style={styles.backdrop}
        >
          <View style={styles.dialog}>
            <Text style={styles.dialogTitle}>
              {editingOriginalHeard ? 'Edit word' : 'Add word'}
            </Text>

            <Text style={styles.fieldLabel}>Heard as</Text>
            <TextInput
              accessibilityLabel="Heard as"
              autoCapitalize="none"
              autoCorrect={false}
              onChangeText={setHeardAs}
              placeholder="e.g. zee scaler"
              placeholderTextColor={colors.textMuted}
              selectionColor={colors.accent}
              style={styles.input}
              value={heardAs}
            />

            <Text style={styles.fieldLabel}>Write as</Text>
            <TextInput
              accessibilityLabel="Write as"
              autoCapitalize="none"
              autoCorrect={false}
              onChangeText={setWriteAs}
              placeholder="e.g. Zscaler"
              placeholderTextColor={colors.textMuted}
              selectionColor={colors.accent}
              style={styles.input}
              value={writeAs}
            />

            <View style={styles.dialogActions}>
              <Button label="Cancel" variant="quiet" onPress={() => setModalOpen(false)} />
              <Button label="Save" onPress={() => void saveEntry()} />
            </View>
          </View>
        </KeyboardAvoidingView>
      </Modal>
    </View>
  );
}

const useStyles = makeStyles((c) => ({
  root: { flex: 1 },
  top: { paddingHorizontal: 16, paddingTop: 4, gap: 12 },
  subtitle: { color: c.textMuted, fontSize: 14, lineHeight: 20 },
  actionsRow: { flexDirection: 'row', alignItems: 'center', gap: 6 },
  addBtn: { flex: 1 },
  metaRow: { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center', paddingHorizontal: 4 },
  metaText: { color: c.textMuted, fontSize: 13 },
  statusText: { color: c.success, fontSize: 13, fontWeight: '500' },
  list: { paddingHorizontal: 16, paddingTop: 12, gap: 10 },
  empty: { color: c.textMuted, fontSize: 15, textAlign: 'center', paddingVertical: 32 },
  cardRow: {
    backgroundColor: c.surface,
    borderRadius: 16,
    paddingLeft: 16,
    paddingRight: 6,
    paddingVertical: 10,
    flexDirection: 'row',
    alignItems: 'center',
    gap: 12,
  },
  pairText: { flex: 1, gap: 2 },
  writeText: { color: c.text, fontSize: 16, fontWeight: '600' },
  heardText: { color: c.textMuted, fontSize: 14 },
  backdrop: {
    flex: 1,
    backgroundColor: 'rgba(0,0,0,0.45)',
    justifyContent: 'center',
    padding: 20,
  },
  dialog: {
    backgroundColor: c.surface,
    borderRadius: 20,
    padding: 20,
    gap: 10,
  },
  dialogTitle: { color: c.text, fontSize: 18, fontWeight: '600', marginBottom: 4 },
  fieldLabel: { color: c.textMuted, fontSize: 13, fontWeight: '500' },
  input: {
    backgroundColor: c.sunken,
    color: c.text,
    borderRadius: 12,
    paddingHorizontal: 14,
    paddingVertical: 12,
    fontSize: 16,
  },
  dialogActions: {
    flexDirection: 'row',
    justifyContent: 'flex-end',
    gap: 10,
    marginTop: 8,
  },
}));
