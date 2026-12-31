import { getNativeModule } from '@native';
import type { HindiScript, ThemeMode } from '@native';
import Constants from 'expo-constants';
import { router } from 'expo-router';
import { Linking, ScrollView, Text } from 'react-native';
import { useSafeAreaInsets } from 'react-native-safe-area-context';

import { Chevron, Row, Section, Segmented, SwitchRow } from '@/components/ui';
import { useAppState } from '@/state/AppState';
import { makeStyles, useTheme } from '@/theme';

/** Set `extra.repository` in app.json to your GitHub address. Until then these links stay hidden. */
const REPOSITORY: string = Constants.expoConfig?.extra?.repository ?? '';

/** Google Play updates the app itself and does not allow links to downloads outside Play. */
const IS_PLAY_BUILD = process.env.EXPO_PUBLIC_STORE === 'play';

const THEMES: { label: string; value: ThemeMode }[] = [
  { label: 'System', value: 'system' },
  { label: 'Light', value: 'light' },
  { label: 'Dark', value: 'dark' },
];

const HINDI_SCRIPTS: { label: string; value: HindiScript }[] = [
  { label: 'हिन्दी', value: 'devanagari' },
  { label: 'Roman', value: 'roman' },
];

const KEEP_READY = [
  { label: '30 sec', value: 30 },
  { label: '1 min', value: 60 },
  { label: '2 min', value: 120 },
  { label: '5 min', value: 300 },
];

export default function SettingsScreen() {
  const { colors } = useTheme();
  const styles = useStyles();
  const insets = useSafeAreaInsets();
  const { settings, setup, languages, updateSettings } = useAppState();

  return (
    <ScrollView contentContainerStyle={[styles.content, { paddingBottom: insets.bottom + 24 }]}>
      <Section>
        <Row
          title="Languages"
          detail={languages.map((l) => l.label).join(', ') || 'None yet'}
          trailing={<Chevron />}
          onPress={() => router.push('/languages')}
        />
        <Row
          title="My words"
          detail="Fix names and technical terms"
          trailing={<Chevron />}
          onPress={() => router.push('/dictionary')}
        />
      </Section>

      <Section title="Voice keyboard">
        <Row
          title="SwarType keyboard"
          detail={setup?.imeEnabled ? 'On' : 'Off. Turn it on in Android settings'}
          detailColor={setup?.imeEnabled ? colors.success : colors.danger}
          trailing={<Chevron external />}
          onPress={() => getNativeModule().openInputMethodSettings()}
        />
        <SwitchRow
          title="Listen right away"
          detail="Start as soon as the keyboard opens"
          value={settings.autoStartListening}
          onChange={(autoStartListening) => updateSettings({ autoStartListening })}
        />
        <SwitchRow
          title="Switch back when done"
          detail="Return to your usual keyboard after dictating"
          value={settings.autoSwitchBack}
          onChange={(autoSwitchBack) => updateSettings({ autoSwitchBack })}
        />
        <SwitchRow
          title="Vibrate on tap"
          value={settings.hapticFeedback}
          onChange={(hapticFeedback) => updateSettings({ hapticFeedback })}
        />
      </Section>

      <Section title="Dictation">
        <SwitchRow
          title="Stop when I pause"
          detail="Finish by itself when you stop talking"
          value={settings.autoStopOnSilence}
          onChange={(autoStopOnSilence) => updateSettings({ autoStopOnSilence })}
        />
        <SwitchRow
          title="Higher accuracy"
          detail="Turn off if your phone feels slow"
          value={settings.beamWidth > 1}
          onChange={(accurate) => updateSettings({ beamWidth: accurate ? 4 : 1 })}
        />
        <SwitchRow
          title="Split long text into paragraphs"
          value={settings.enableParagraphs}
          onChange={(enableParagraphs) => updateSettings({ enableParagraphs })}
        />
        <SwitchRow
          title="Spoken commands"
          detail="Pause, then say a command on its own"
          value={settings.spokenCommandsEnabled}
          onChange={(spokenCommandsEnabled) => updateSettings({ spokenCommandsEnabled })}
        />
        <Text style={styles.note}>
          Commands: “new line” / “नई लाइन”, “new paragraph” / “नया पैराग्राफ”, “delete that” / “यह हटाओ”.
        </Text>
        <Segmented
          label="Hindi output"
          options={HINDI_SCRIPTS}
          value={settings.hindiScript}
          onChange={(hindiScript) => updateSettings({ hindiScript })}
        />
        <Text style={styles.note}>
          Auto-detect picks one language per dictation, so heavily mixed Hinglish can still be wrong.
        </Text>
        <Segmented
          label="Stay ready after dictating"
          options={KEEP_READY}
          value={settings.idleUnloadSeconds}
          onChange={(idleUnloadSeconds) => updateSettings({ idleUnloadSeconds })}
        />
        <Text style={styles.note}>Longer starts faster next time, but uses more memory.</Text>
      </Section>

      <Section title="Appearance">
        <Segmented
          label="Theme"
          options={THEMES}
          value={settings.themeMode}
          onChange={(themeMode) => updateSettings({ themeMode })}
        />
      </Section>

      <Section title="More">
        <Row
          title="Use in other keyboards"
          detail="Make SwarType the voice input for HeliBoard, FlorisBoard and others"
          trailing={<Chevron external />}
          onPress={() => getNativeModule().openVoiceInputSettings()}
        />
        <Row title="Set up again" trailing={<Chevron />} onPress={() => router.push('/onboarding')} />
        {IS_PLAY_BUILD || !REPOSITORY ? null : (
          <Row
            title="Check for updates"
            detail={`Opens the download page. You have version ${Constants.expoConfig?.version}`}
            trailing={<Chevron external />}
            onPress={() => Linking.openURL(`${REPOSITORY}/releases/latest`)}
          />
        )}
        {REPOSITORY ? (
          <>
            <Row
              title="Privacy policy"
              detail="What you say stays on this phone"
              trailing={<Chevron external />}
              onPress={() => Linking.openURL(`${REPOSITORY}/blob/main/PRIVACY.md`)}
            />
            <Row
              title="Source code"
              detail="SwarType is free and open source"
              trailing={<Chevron external />}
              onPress={() => Linking.openURL(REPOSITORY)}
            />
          </>
        ) : null}
        <Row title="Open-source licences" trailing={<Chevron />} onPress={() => router.push('/licences')} />
      </Section>

      <Text style={styles.version}>
        SwarType {Constants.expoConfig?.version}
        {'\n'}Speech recognition by TinyASR
      </Text>
    </ScrollView>
  );
}

const useStyles = makeStyles((c) => ({
  content: { paddingHorizontal: 16, paddingTop: 4, gap: 24 },
  note: {
    color: c.textMuted,
    fontSize: 14,
    lineHeight: 19,
    paddingHorizontal: 16,
    paddingBottom: 12,
  },
  version: { color: c.textMuted, fontSize: 14, lineHeight: 21, textAlign: 'center' },
}));
