/* Copyright (C) 2011 [Gobierno de Espana]
 * This file is part of "Cliente @Firma".
 * "Cliente @Firma" is free software; you can redistribute it and/or modify it under the terms of:
 *   - the GNU General Public License as published by the Free Software Foundation;
 *     either version 2 of the License, or (at your option) any later version.
 *   - or The European Software License; either version 1.1 or (at your option) any later version.
 * Date: 11/01/11
 * You may contact the copyright holder at: soporte.afirma5@mpt.es
 */

package es.gob.afirma.android;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import es.gob.afirma.R;
import es.gob.afirma.android.gui.FileArrayAdapter;
import es.gob.afirma.android.gui.FileOption;
import es.gob.afirma.android.util.Utils;

/** Actividad Android para la elecci&oacute;n de un fichero en el almacenamiento del dispositivo. */
public final class 	FileChooserActivity extends AppCompatActivity {

	private static final String ES_GOB_AFIRMA = "es.gob.afirma"; //$NON-NLS-1$

	private static final String SAVE_INSTANCE_KEY_CURRENT_DIR = "currentDir"; //$NON-NLS-1$
	private static final String SAVE_INSTANCE_KEY_INITIAL_DIR = "initialDir"; //$NON-NLS-1$

	static final String RESULT_DATA_STRING_FILENAME = "filename"; //$NON-NLS-1$

	private String[] excludedDirs = new String[0];

	private File currentDir;

	private String initialDirectoryName = null;

	private String extFilters = null;

	private ListView fileListView;

	@Override
	public void onCreate(final Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_file_chooser);

		Utils.registerBackPressedCallback(
				this,
				new Runnable() {
					@Override
					public void run() {
						if (initialDirectoryName.equals(currentDir.getName())) {
							setResult(RESULT_CANCELED);
							finish();
						} else {
							currentDir = currentDir.getParentFile();
							fill(currentDir);
						}
					}
				}
		);

		fileListView = findViewById(android.R.id.list);

		fileListView.setOnItemClickListener(
				new AdapterView.OnItemClickListener() {
					@Override
					public void onItemClick(AdapterView<?> parent,
											View view,
											int position,
											long id) {

						FileOption item = (FileOption) parent.getItemAtPosition(position);

						if (item.isDirectory()) {
							currentDir = new File(item.getPath());
							fill(currentDir);
						} else {
							onFileClick(item);
						}
					}
				}
		);

		// Establecemos los filtros por extension de fichero
		this.extFilters = getIntent().getExtras().getString("es.gob.afirma.android.exts"); //$NON-NLS-1$
		this.excludedDirs = getIntent().getExtras().getStringArray("es.gob.afirma.android.excludedDirs"); //$NON-NLS-1$

		// Establecemos el titulo de la ventana
		final String title = getIntent().getExtras().getString("es.gob.afirma.android.title"); //$NON-NLS-1$
		if (title != null) {
			setTitle(title);
		}

		if (savedInstanceState != null && savedInstanceState.containsKey(SAVE_INSTANCE_KEY_INITIAL_DIR)) {
			this.initialDirectoryName = savedInstanceState.getString(SAVE_INSTANCE_KEY_INITIAL_DIR);
			if (savedInstanceState.containsKey(SAVE_INSTANCE_KEY_CURRENT_DIR)) {
				this.currentDir = new File(savedInstanceState.getString(SAVE_INSTANCE_KEY_CURRENT_DIR));
			}
		}

		if (this.currentDir == null) {
			if (Environment.MEDIA_MOUNTED.equals(Environment.getExternalStorageState())) {
				this.currentDir = Environment.getExternalStorageDirectory();
			}
			else {
				this.currentDir = Environment.getDownloadCacheDirectory();
			}
			this.initialDirectoryName = this.currentDir.getName();
		}

		Logger.d(ES_GOB_AFIRMA, "Se abre el directorio: " + this.currentDir.getAbsolutePath());  //$NON-NLS-1$

		fill(this.currentDir);
	}

	private void fill(final File f) {

		TextView currentDirectory = ((TextView) findViewById(R.id.current_directory));
		currentDirectory.setText(getString(R.string.file_chooser_directorio_actual, f.getName()));  //$NON-NLS-1$
		ViewCompat.setAccessibilityHeading(currentDirectory, true);

		final List<FileOption> dir = new ArrayList<>();
		final List<FileOption> fls = new ArrayList<>();
		if(f.listFiles() != null) {
			for (final File ff : f.listFiles()) {
				// No mostramos ficheros ni directorios ocultos
				if (ff.getName().startsWith(".")) { //$NON-NLS-1$
					continue;
				}
				// Si es un directorio y no esta en el listado de excluidos...
				if (ff.isDirectory() && !arrayContains(ff.getName(), this.excludedDirs)) {
					dir.add(new FileOption(ff));
				} else {
					if (this.extFilters == null) {
						fls.add(new FileOption(ff));
					} else {
						for (final String extFilter : this.extFilters.split(",")) { //$NON-NLS-1$
							if (ff.getName().toLowerCase(Locale.ENGLISH).endsWith(extFilter)) {
								fls.add(new FileOption(ff));
								break;
							}
						}
					}
				}
			}
		}

		Collections.sort(dir);
		Collections.sort(fls);
		dir.addAll(fls);
		if (!f.getName().equalsIgnoreCase(this.initialDirectoryName)) {
			dir.add(0, new FileOption(f, true));
		}

		final FileArrayAdapter adapter = new FileArrayAdapter(
				FileChooserActivity.this,
				R.layout.array_adapter_file_chooser,
				dir);
		fileListView.setAdapter(adapter);
	}

	private static boolean arrayContains(final String key, final String[] array) {
		if (array == null) {
			return false;
		}
		for (final String s : array) {
			if (s.equals(key)) {
				return true;
			}
		}
		return false;
	}

	private void onFileClick(final FileOption o) {
		final Intent dataIntent = new Intent();
		dataIntent.putExtra(RESULT_DATA_STRING_FILENAME, o.getPath());
		setResult(Activity.RESULT_OK, dataIntent);
		finish();
	}

	@Override
	protected void onSaveInstanceState(final Bundle outState) {
		super.onSaveInstanceState(outState);

		outState.putString(SAVE_INSTANCE_KEY_CURRENT_DIR, this.currentDir.getAbsolutePath());
		outState.putString(SAVE_INSTANCE_KEY_INITIAL_DIR, this.initialDirectoryName);
	}

	@Override
	protected void attachBaseContext(Context base) {
		super.attachBaseContext(LocaleHelper.onAttach(base));
	}
}